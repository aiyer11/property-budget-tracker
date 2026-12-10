package com.property.budget.tracker.budget.persistance;

import com.property.budget.tracker.budget.domain.BudgetAllocation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface BudgetAllocationRepository extends JpaRepository<BudgetAllocation, Long> {

    Optional<BudgetAllocation> findByMonthStartAndCategoryIdOrderByMonthStart(
            LocalDate monthStart, Long categoryId);

    Optional<BudgetAllocation> findByMonthStartAndCategoryId(LocalDate monthStart, Long categoryId);

    Optional<BudgetAllocation> findByMonthStartAndCategoryIdOrderByCategoryId(
            LocalDate monthStart, Long categoryId);

    boolean existsByMonthStartAndCategoryId(LocalDate monthStart, Long categoryId);
}
