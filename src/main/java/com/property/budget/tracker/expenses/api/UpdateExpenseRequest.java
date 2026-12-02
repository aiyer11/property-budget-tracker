package com.property.budget.tracker.expenses.api;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.openapitools.jackson.nullable.JsonNullable;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateExpenseRequest(
        JsonNullable<@NotNull LocalDate> date,
        JsonNullable<@NotBlank String> description,
        JsonNullable<@NotNull @Digits(integer = 12, fraction = 2) BigDecimal> amount,
        JsonNullable<@Positive Long> categoryId,
        JsonNullable<@NotNull @Positive Long> paymentAccountId,
        JsonNullable<String> note) {}
