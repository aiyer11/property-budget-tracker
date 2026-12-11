package com.property.budget.tracker.categories.application;

import com.property.budget.tracker.categories.api.CategoryLookup;
import com.property.budget.tracker.categories.api.CategorySummary;
import com.property.budget.tracker.categories.domain.Category;
import com.property.budget.tracker.categories.exceptions.CategoryNotFoundException;
import com.property.budget.tracker.categories.exceptions.DuplicateCategoryException;
import com.property.budget.tracker.categories.exceptions.InvalidCategoryException;
import com.property.budget.tracker.categories.persistance.CategoryRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService implements CategoryLookup {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Category create(String name, String type, String description) {
        Category category = new Category();
        String normalizedName = requireText(name, "name");
        if (categoryRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new DuplicateCategoryException(normalizedName);
        }
        category.setName(normalizedName);
        category.setType(requireText(type, "type"));
        category.setDescription(description);
        category.setActive(true);
        return categoryRepository.save(category);
    }

    public Category renameCategory(String currentName, String newName) {
        Category category =
                categoryRepository
                        .findByNameIgnoreCase(requireText(currentName, "name"))
                        .orElseThrow(() -> new CategoryNotFoundException(currentName));
        String normalizedNewName = requireText(newName, "name");
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(
                normalizedNewName, category.getId())) {
            throw new DuplicateCategoryException(normalizedNewName);
        }
        category.setName(normalizedNewName);
        return categoryRepository.save(category);
    }

    public Category updateCategory(
            Long id, String name, String type, String description, boolean isActive) {
        Category category =
                categoryRepository
                        .findById(id)
                        .orElseThrow(() -> new CategoryNotFoundException(id));
        String normalizedName = requireText(name, "name");
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(normalizedName, category.getId())) {
            throw new DuplicateCategoryException(normalizedName);
        }
        category.setName(normalizedName);
        category.setType(requireText(type, "type"));
        category.setDescription(description);
        category.setActive(isActive);
        return categoryRepository.save(category);
    }

    public List<Category> getCategoriesByType(String type) {
        return categoryRepository.findByType(requireText(type, "type"));
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
    }

    public Category findByName(String name) {
        return categoryRepository
                .findByNameIgnoreCase(requireText(name, "name"))
                .orElseThrow(() -> new CategoryNotFoundException(name));
    }

    public List<Category> getAllActiveCategories() {
        return categoryRepository.findByIsActiveTrue();
    }

    public void deactivateCategory(Long id) {
        Category category =
                categoryRepository
                        .findById(id)
                        .orElseThrow(() -> new CategoryNotFoundException(id));
        category.setActive(false);
        categoryRepository.save(category);
    }

    @Override
    public Optional<CategorySummary> getCategorySummaryById(Long id) {
        return categoryRepository
                .findById(id)
                .map(category ->
                        new CategorySummary(
                                category.getId(), category.getName(), category.getType()));
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidCategoryException(field + " must not be blank");
        }
        return value.trim();
    }
}
