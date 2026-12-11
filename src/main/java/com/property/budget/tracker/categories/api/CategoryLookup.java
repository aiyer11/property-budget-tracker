package com.property.budget.tracker.categories.api;

import java.util.Optional;

public interface CategoryLookup {
    Optional<CategorySummary> getCategorySummaryById(Long categoryId);
}
