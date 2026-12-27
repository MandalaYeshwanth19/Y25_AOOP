
package com.example.backend.service.feedback.category;

import com.example.backend.dto.feedback.category.CategoryRequest;
import com.example.backend.dto.feedback.category.CategoryResponse;
import com.example.backend.entity.feedback.category.FeedbackCategory;
import com.example.backend.entity.organization.Organization;
import com.example.backend.entity.user.User;
import com.example.backend.enums.UserRole;
import com.example.backend.repository.feedback.category.FeedbackCategoryRepository;
import com.example.backend.repository.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminCategoryService {

    private final FeedbackCategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public AdminCategoryService(
            FeedbackCategoryRepository categoryRepository,
            UserRepository userRepository
    ) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories(Long userId) {

        User admin = getActiveAdmin(userId);
        Organization organization = admin.getOrganization();

        return categoryRepository.findByOrganization(organization)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse createCategory(
            Long userId,
            CategoryRequest request
    ) {

        User admin = getActiveAdmin(userId);
        Organization organization = admin.getOrganization();

        String name = request.getName().trim();

        if (categoryRepository.existsByNameIgnoreCaseAndOrganization(
                name,
                organization
        )) {
            throw new IllegalArgumentException(
                    "A category with this name already exists"
            );
        }

        FeedbackCategory category = new FeedbackCategory();
        category.setOrganization(organization);
        category.updateDetails(name, request.getDescription().trim());

        if (validateStatus(request.getStatus())) {
            category.activate();
        } else {
            category.deactivate();
        }

        FeedbackCategory savedCategory = categoryRepository.save(category);

        return convertToResponse(savedCategory);
    }

    @Transactional
    public CategoryResponse updateCategory(
            Long userId,
            Long categoryId,
            CategoryRequest request
    ) {

        User admin = getActiveAdmin(userId);
        Organization organization = admin.getOrganization();

        FeedbackCategory category = categoryRepository
                .findByIdAndOrganization(categoryId, organization)
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found")
                );

        String name = request.getName().trim();

        if (!category.getName().equalsIgnoreCase(name)
                && categoryRepository.existsByNameIgnoreCaseAndOrganization(
                name,
                organization
        )) {
            throw new IllegalArgumentException(
                    "A category with this name already exists"
            );
        }

        category.updateDetails(name, request.getDescription().trim());

        if (validateStatus(request.getStatus())) {
            category.activate();
        } else {
            category.deactivate();
        }

        return convertToResponse(categoryRepository.save(category));
    }

    @Transactional
    public void deactivateCategory(Long userId, Long categoryId) {

        User admin = getActiveAdmin(userId);
        Organization organization = admin.getOrganization();

        FeedbackCategory category = categoryRepository
                .findByIdAndOrganization(categoryId, organization)
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found")
                );

        category.deactivate();
        categoryRepository.save(category);
    }

    private User getActiveAdmin(Long userId) {

        User admin = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        if (!Boolean.TRUE.equals(admin.getActive())
                || !Boolean.TRUE.equals(admin.getOrganization().getActive())) {
            throw new IllegalArgumentException("Account is inactive");
        }

        if (admin.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException(
                    "Only administrators can manage categories"
            );
        }

        return admin;
    }

    private Boolean validateStatus(String status) {

        if (status == null || status.equals("ACTIVE")) {
            return true;
        }

        if (status.equals("INACTIVE")) {
            return false;
        }

        throw new IllegalArgumentException("Invalid category status");
    }

    private CategoryResponse convertToResponse(FeedbackCategory category) {

        String organizationType = switch (
                category.getOrganization().getOrganizationType()
                ) {
            case EDUCATIONAL_INSTITUTION -> "educational";
            case COMPANY -> "company";
            case BUSINESS -> "business";
            case OTHER -> "other";
        };

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                organizationType,
                category.isActive() ? "ACTIVE" : "INACTIVE"
        );
    }
}
