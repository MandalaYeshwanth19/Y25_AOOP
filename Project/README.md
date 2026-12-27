# FeedbackAI

FeedbackAI is an enterprise feedback management and AI-powered sentiment analytics platform built with Spring Boot, React, and Google Gemini.

## Features
- **Multi-Tenant Organization Management**: Isolated organization scopes, unique join codes, and role-based permissions (`ADMIN`, `MEMBER`, `RESPONDENT`).
- **Dynamic Form Builder**: Custom feedback forms with support for star ratings, single choice, multiple choice, short text, long text, and yes/no questions.
- **Respondent Experience**: Clean interface for completing surveys, progress tracking, and optional anonymous feedback submission.
- **AI Sentiment & Topic Analytics**: Powered by Google Gemini GenAI SDK with MySQL response caching to minimize API costs and optimize response times.
- **Analytical Reports & CSV Export**: Aggregated rating trends, category comparisons, sentiment distribution, and report downloads.
- **Notifications**: Automated notifications for administrators when new feedback responses are received.

## Project Structure
- `backend/`: Java 17 + Spring Boot 4.2.0 Web MVC, Spring Data JPA, MySQL, and Google GenAI SDK.
- `frontend/`: React 19 + Vite + Tailwind CSS v4 + Lucide React.
- `development/`: Audit reports, test plans, test results, verification logs, and implementation reports.
- `docs/`: Comprehensive architecture documentation, API reference guide, database schema design, and setup guide.

## Documentation
- [Architecture Documentation](docs/architecture.md)
- [API Documentation](docs/api-documentation.md)
- [Database Schema Design](docs/database-design.md)
- [Setup & Installation Guide](docs/setup-guide.md)
- [Implementation Report](development/reports/implementation-report.md)
