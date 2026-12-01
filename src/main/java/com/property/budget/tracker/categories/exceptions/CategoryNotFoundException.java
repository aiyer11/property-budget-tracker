package com.property.budget.tracker.categories.exceptions;

public class CategoryNotFoundException extends RuntimeException {

    public CategoryNotFoundException(Long id) {
        super("Category not found with id: " + id);
    }

    public CategoryNotFoundException(String name) {
        super("Category not found with name: " + name);
    }
}
