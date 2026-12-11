package com.property.budget.tracker.budget.persistance;

import com.property.budget.tracker.budget.domain.BudgetAllocation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BudgetAllocationRepository extends JpaRepository<BudgetAllocation, Long> {

    Optional<BudgetAllocation> findByMonthStartAndCategoryId(LocalDate monthStart, Long categoryId);

    List<BudgetAllocation> findAllByMonthStart(LocalDate monthStart);

    boolean existsByMonthStartAndCategoryId(LocalDate monthStart, Long categoryId);
}
