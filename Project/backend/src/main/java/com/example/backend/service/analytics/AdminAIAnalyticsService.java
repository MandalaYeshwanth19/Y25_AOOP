
package com.example.backend.service.analytics;

import com.example.backend.ai.service.GeminiService;
import com.example.backend.dto.analytics.AIAnalyticsResponse;
import com.example.backend.dto.analytics.AnalyticsFreshnessResponse;
import com.example.backend.dto.analytics.ConcernAnalyticsResponse;
import com.example.backend.dto.analytics.GenerateAnalysisRequest;
import com.example.backend.dto.analytics.SentimentAnalyticsResponse;
import com.example.backend.dto.analytics.SuggestionAnalyticsResponse;
import com.example.backend.dto.analytics.TopicAnalyticsResponse;
import com.example.backend.entity.analytics.FeedbackAnalysis;
import com.example.backend.entity.feedback.submission.FeedbackAnswer;
import com.example.backend.entity.feedback.category.FeedbackCategory;
import com.example.backend.entity.feedback.submission.FeedbackSubmission;
import com.example.backend.entity.organization.Organization;
import com.example.backend.entity.user.User;
import com.example.backend.enums.UserRole;
import com.example.backend.repository.analytics.FeedbackAnalysisRepository;
import com.example.backend.repository.feedback.submission.FeedbackAnswerRepository;
import com.example.backend.repository.feedback.category.FeedbackCategoryRepository;
import com.example.backend.repository.feedback.submission.FeedbackSubmissionRepository;
import com.example.backend.repository.user.UserRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AdminAIAnalyticsService {

    private final UserRepository userRepository;
    private final FeedbackSubmissionRepository feedbackSubmissionRepository;
    private final FeedbackAnswerRepository feedbackAnswerRepository;
    private final FeedbackCategoryRepository feedbackCategoryRepository;
    private final FeedbackAnalysisRepository feedbackAnalysisRepository;
    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    public AdminAIAnalyticsService(
            UserRepository userRepository,
            FeedbackSubmissionRepository feedbackSubmissionRepository,
            FeedbackAnswerRepository feedbackAnswerRepository,
            FeedbackCategoryRepository feedbackCategoryRepository,
            FeedbackAnalysisRepository feedbackAnalysisRepository,
            GeminiService geminiService,
            ObjectMapper objectMapper
    ) {
        this.userRepository = userRepository;
        this.feedbackSubmissionRepository = feedbackSubmissionRepository;
        this.feedbackAnswerRepository = feedbackAnswerRepository;
        this.feedbackCategoryRepository = feedbackCategoryRepository;
        this.feedbackAnalysisRepository = feedbackAnalysisRepository;
        this.geminiService = geminiService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public AIAnalyticsResponse getAnalytics(
            Long userId,
            String dateRange,
            String categoryId
    ) {
        User admin = getAuthorizedAdmin(userId);
        validateDateRange(dateRange);

        Long selectedCategoryId = parseCategoryId(categoryId);

        Optional<FeedbackAnalysis> analysis = findLatestAnalysis(
                admin.getOrganization(),
                selectedCategoryId,
                dateRange
        );

        return analysis
                .map(savedAnalysis -> buildResponse(
                        savedAnalysis,
                        admin.getOrganization()
                ))
                .orElseGet(() -> buildEmptyResponse(admin.getOrganization()));
    }

    @Transactional(readOnly = true)
    public AnalyticsFreshnessResponse getAnalyticsStatus(
            Long userId,
            String dateRange,
            String categoryId
    ) {
        User admin = getAuthorizedAdmin(userId);
        validateDateRange(dateRange);

        Long selectedCategoryId = parseCategoryId(categoryId);
        Organization organization = admin.getOrganization();

        if (selectedCategoryId != null) {
            feedbackCategoryRepository
                    .findByIdAndOrganizationAndActiveTrue(
                            selectedCategoryId,
                            organization
                    )
                    .orElseThrow(() ->
                            new IllegalArgumentException("Invalid feedback category")
                    );
        }

        Optional<FeedbackAnalysis> savedAnalysis = findLatestAnalysis(
                organization,
                selectedCategoryId,
                dateRange
        );

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime periodStart = getPeriodStart(dateRange, now);

        Optional<LocalDateTime> latestSubmission =
                feedbackSubmissionRepository.findLatestSubmissionTime(
                        organization.getId(),
                        selectedCategoryId,
                        periodStart,
                        now
                );

        boolean needsRefresh = latestSubmission
                .map(latest -> savedAnalysis
                        .map(analysis -> analysis.needsRefresh(latest))
                        .orElse(true))
                .orElse(false);

        return new AnalyticsFreshnessResponse(needsRefresh);
    }

    @Transactional
    public AIAnalyticsResponse generateAnalysis(
            Long userId,
            GenerateAnalysisRequest request
    ) {
        User admin = getAuthorizedAdmin(userId);

        if (request == null) {
            throw new IllegalArgumentException("Analysis request is required");
        }

        String dateRange = request.getDateRange();
        validateDateRange(dateRange);

        Long categoryId = parseCategoryId(request.getCategoryId());

        Organization organization = admin.getOrganization();
        FeedbackCategory category = null;

        if (categoryId != null) {
            category = feedbackCategoryRepository
                    .findByIdAndOrganizationAndActiveTrue(categoryId, organization)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Invalid feedback category")
                    );
        }

        LocalDateTime periodEnd = LocalDateTime.now();
        LocalDateTime periodStart = getPeriodStart(dateRange, periodEnd);

        List<FeedbackSubmission> submissions =
                feedbackSubmissionRepository.findFilteredSubmissions(
                        organization.getId(),
                        null,
                        categoryId,
                        periodStart,
                        periodEnd
                );

        List<String> feedbackTexts = new ArrayList<>();

        for (FeedbackSubmission submission : submissions) {
            List<FeedbackAnswer> answers =
                    feedbackAnswerRepository.findBySubmissionId(submission.getId());

            for (FeedbackAnswer answer : answers) {
                String answerText = answer.getAnswerText();

                if (answerText != null && !answerText.isBlank()) {
                    String questionText = answer.getQuestion().getQuestionText();

                    feedbackTexts.add(
                            "Question: " + questionText + "\nAnswer: " + answerText
                    );
                }
            }
        }

        if (feedbackTexts.isEmpty()) {
            throw new IllegalStateException(
                    "No feedback answers are available for the selected filters"
            );
        }

        String geminiResponse = geminiService.analyzeFeedback(feedbackTexts);
        JsonNode analysisJson = parseGeminiResponse(
                geminiResponse,
                feedbackTexts.size()
        );

        int positiveCount = 0;
        int neutralCount = 0;
        int negativeCount = 0;

        for (JsonNode sentiment : analysisJson.get("sentiments")) {
            switch (sentiment.asText()) {
                case "positive" -> positiveCount++;
                case "neutral" -> neutralCount++;
                case "negative" -> negativeCount++;
                default -> throw new IllegalStateException(
                        "Gemini returned an invalid sentiment label"
                );
            }
        }

        FeedbackAnalysis analysis = new FeedbackAnalysis();
        analysis.recordAnalysis(
                organization,
                category,
                dateRange,
                periodStart.toLocalDate(),
                periodEnd.toLocalDate(),
                feedbackTexts.size(),
                positiveCount,
                neutralCount,
                negativeCount,
                getText(analysisJson, "summary"),
                getArrayJson(analysisJson, "topics"),
                getArrayJson(analysisJson, "concerns"),
                getArrayJson(analysisJson, "suggestions")
        );

        FeedbackAnalysis savedAnalysis =
                feedbackAnalysisRepository.save(analysis);

        return buildResponse(savedAnalysis, organization);
    }

    private Optional<FeedbackAnalysis> findLatestAnalysis(
            Organization organization,
            Long selectedCategoryId,
            String dateRange
    ) {
        if (selectedCategoryId == null) {
            return feedbackAnalysisRepository
                    .findFirstByOrganizationAndCategoryIsNullAndDateRangeOrderByGeneratedAtDesc(
                            organization,
                            dateRange
                    );
        }

        return feedbackAnalysisRepository
                .findFirstByOrganizationAndCategoryIdAndDateRangeOrderByGeneratedAtDesc(
                        organization,
                        selectedCategoryId,
                        dateRange
                );
    }

    private User getAuthorizedAdmin(Long userId) {
        User admin = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Administrator not found")
                );

        if (!admin.isActive() || admin.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Access denied");
        }

        Organization organization = admin.getOrganization();

        if (organization == null || !organization.isActive()) {
            throw new IllegalStateException(
                    "Administrator does not belong to an active organization"
            );
        }

        return admin;
    }

    private void validateDateRange(String dateRange) {
        if (dateRange == null ||
                !(dateRange.equals("30d") ||
                        dateRange.equals("90d") ||
                        dateRange.equals("all"))) {
            throw new IllegalArgumentException("Invalid date range");
        }
    }

    private Long parseCategoryId(String categoryId) {
        if (categoryId == null ||
                categoryId.isBlank() ||
                categoryId.equalsIgnoreCase("all")) {
            return null;
        }

        try {
            long parsedId = Long.parseLong(categoryId);

            if (parsedId <= 0) {
                throw new IllegalArgumentException("Invalid category ID");
            }

            return parsedId;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid category ID");
        }
    }

    private LocalDateTime getPeriodStart(
            String dateRange,
            LocalDateTime periodEnd
    ) {
        return switch (dateRange) {
            case "30d" -> periodEnd.minusDays(30);
            case "90d" -> periodEnd.minusDays(90);
            case "all" -> null;
            default -> throw new IllegalArgumentException("Invalid date range");
        };
    }

    private AIAnalyticsResponse buildResponse(
            FeedbackAnalysis analysis,
            Organization organization
    ) {
        int total = analysis.getAnalyzedResponses();

        int[] percentages = calculateSentimentPercentages(
                analysis.getPositiveCount(),
                analysis.getNeutralCount(),
                analysis.getNegativeCount(),
                total
        );

        SentimentAnalyticsResponse positive =
                new SentimentAnalyticsResponse(
                        percentages[0],
                        analysis.getPositiveCount()
                );

        SentimentAnalyticsResponse neutral =
                new SentimentAnalyticsResponse(
                        percentages[1],
                        analysis.getNeutralCount()
                );

        SentimentAnalyticsResponse negative =
                new SentimentAnalyticsResponse(
                        percentages[2],
                        analysis.getNegativeCount()
                );
        AIAnalyticsResponse.Metrics metrics =
                new AIAnalyticsResponse.Metrics(total);

        AIAnalyticsResponse.SentimentDistribution sentiment =
                new AIAnalyticsResponse.SentimentDistribution(
                        positive,
                        neutral,
                        negative
                );

        AIAnalyticsResponse.AnalysisSummary summary =
                new AIAnalyticsResponse.AnalysisSummary(
                        analysis.getSummary(),
                        analysis.getGeneratedAt(),
                        total
                );

        return new AIAnalyticsResponse(
                metrics,
                sentiment,
                summary,
                parseTopics(analysis.getTopicsJson()),
                parseConcerns(analysis.getConcernsJson()),
                parseSuggestions(analysis.getSuggestionsJson()),
                getCategoryOptions(organization)
        );
    }

    private AIAnalyticsResponse buildEmptyResponse(
            Organization organization
    ) {
        SentimentAnalyticsResponse emptySentiment =
                new SentimentAnalyticsResponse(0, 0);

        AIAnalyticsResponse.Metrics metrics =
                new AIAnalyticsResponse.Metrics(0);

        AIAnalyticsResponse.SentimentDistribution sentiment =
                new AIAnalyticsResponse.SentimentDistribution(
                        emptySentiment,
                        emptySentiment,
                        emptySentiment
                );

        AIAnalyticsResponse.AnalysisSummary summary =
                new AIAnalyticsResponse.AnalysisSummary(
                        "No AI analysis has been generated for these filters yet.",
                        null,
                        0
                );

        return new AIAnalyticsResponse(
                metrics,
                sentiment,
                summary,
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                getCategoryOptions(organization)
        );
    }

    private int[] calculateSentimentPercentages(
            int positiveCount,
            int neutralCount,
            int negativeCount,
            int total
    ) {
        if (total <= 0) {
            return new int[]{0, 0, 0};
        }

        int[] counts = {
                positiveCount,
                neutralCount,
                negativeCount
        };

        int[] percentages = new int[3];
        double[] remainders = new double[3];

        int allocated = 0;

        for (int i = 0; i < counts.length; i++) {
            double exactPercentage = counts[i] * 100.0 / total;

            percentages[i] = (int) Math.floor(exactPercentage);
            remainders[i] = exactPercentage - percentages[i];

            allocated += percentages[i];
        }

        int remaining = 100 - allocated;

        for (int i = 0; i < remaining; i++) {
            int bestIndex = 0;

            for (int j = 1; j < remainders.length; j++) {
                if (remainders[j] > remainders[bestIndex]) {
                    bestIndex = j;
                }
            }

            percentages[bestIndex]++;
            remainders[bestIndex] = -1.0;
        }

        return percentages;
    }
    private List<AIAnalyticsResponse.CategoryOption> getCategoryOptions(
            Organization organization
    ) {
        return feedbackCategoryRepository.findByOrganization(organization)
                .stream()
                .filter(FeedbackCategory::isActive)
                .map(category -> new AIAnalyticsResponse.CategoryOption(
                        category.getId(),
                        category.getName()
                ))
                .toList();
    }

    private JsonNode parseGeminiResponse(
            String response,
            int expectedSentimentCount
    ) {
        try {
            String cleanedResponse = response.trim();

            if (cleanedResponse.startsWith("```")) {
                cleanedResponse = cleanedResponse
                        .replaceFirst("^```(?:json)?\\s*", "")
                        .replaceFirst("\\s*```$", "");
            }

            JsonNode json = objectMapper.readTree(cleanedResponse);

            if (json == null || !json.isObject() ||
                    !json.hasNonNull("summary") ||
                    !json.get("summary").isTextual() ||
                    !json.has("sentiments") ||
                    !json.get("sentiments").isArray()) {
                throw new IllegalStateException(
                        "Gemini returned an incomplete analysis"
                );
            }

            JsonNode sentiments = json.get("sentiments");

            if (sentiments.size() != expectedSentimentCount) {
                throw new IllegalStateException(
                        "Gemini returned " + sentiments.size()
                                + " sentiment labels for "
                                + expectedSentimentCount + " answers"
                );
            }

            for (JsonNode sentiment : sentiments) {
                if (!sentiment.isTextual()) {
                    throw new IllegalStateException(
                            "Gemini returned a non-text sentiment label"
                    );
                }

                String label = sentiment.asText();

                if (!label.equals("positive")
                        && !label.equals("neutral")
                        && !label.equals("negative")) {
                    throw new IllegalStateException(
                            "Gemini returned an invalid sentiment label: " + label
                    );
                }
            }

            return json;
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to parse Gemini analysis response: "
                            + exception.getMessage(),
                    exception
            );
        }
    }
    private int getInteger(JsonNode json, String fieldName) {
        JsonNode value = json.get(fieldName);

        if (value == null || !value.canConvertToInt()) {
            return 0;
        }

        return Math.max(0, value.asInt());
    }

    private String getText(JsonNode json, String fieldName) {
        JsonNode value = json.get(fieldName);

        if (value == null || value.isNull()) {
            return "";
        }

        return value.asText();
    }

    private String getArrayJson(JsonNode json, String fieldName) {
        JsonNode value = json.get(fieldName);

        if (value == null || !value.isArray()) {
            return "[]";
        }

        return value.toString();
    }

    private List<TopicAnalyticsResponse> parseTopics(String json) {
        List<TopicAnalyticsResponse> topics = new ArrayList<>();

        try {
            JsonNode array = objectMapper.readTree(json);

            if (array.isArray()) {
                long id = 1;

                for (JsonNode item : array) {
                    topics.add(new TopicAnalyticsResponse(
                            id++,
                            getText(item, "name"),
                            getInteger(item, "mentions")
                    ));
                }
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to read saved topics", exception);
        }

        return topics;
    }

    private List<ConcernAnalyticsResponse> parseConcerns(String json) {
        List<ConcernAnalyticsResponse> concerns = new ArrayList<>();

        try {
            JsonNode array = objectMapper.readTree(json);

            if (array.isArray()) {
                long id = 1;

                for (JsonNode item : array) {
                    concerns.add(new ConcernAnalyticsResponse(
                            id++,
                            getText(item, "name"),
                            getInteger(item, "count"),
                            getText(item, "severity")
                    ));
                }
            }
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to read saved concerns",
                    exception
            );
        }

        return concerns;
    }

    private List<SuggestionAnalyticsResponse> parseSuggestions(String json) {
        List<SuggestionAnalyticsResponse> suggestions = new ArrayList<>();

        try {
            JsonNode array = objectMapper.readTree(json);

            if (array.isArray()) {
                long id = 1;

                for (JsonNode item : array) {
                    suggestions.add(new SuggestionAnalyticsResponse(
                            id++,
                            getText(item, "text")
                    ));
                }
            }
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to read saved suggestions",
                    exception
            );
        }

        return suggestions;
    }
}

