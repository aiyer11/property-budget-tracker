package com.property.budget.tracker.budget.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
        name = "budget_allocation",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_budget_allocations_month_category",
                    columnNames = {"budget_month", "category_id"})
        })
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BudgetAllocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "budget_month", nullable = false)
    private LocalDate monthStart;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(name = "planned_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal plannedAmount;
}
