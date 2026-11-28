package com.portfolio.finance.dto;

import com.portfolio.finance.model.Category;

import java.math.BigDecimal;
import java.util.List;

/** Aggregate dashboard figures for the finance tracker. */
public record StatsResponse(
        BigDecimal balance,
        BigDecimal income,
        BigDecimal expenses,
        BigDecimal savingsRate,
        List<CategoryTotal> byCategory,
        List<MonthlyPoint> monthly
) {
    /** Total expense amount for a single category (EXPENSE transactions only). */
    public record CategoryTotal(Category category, BigDecimal total) {}

    /** Income vs. expense totals for a calendar month (YYYY-MM). */
    public record MonthlyPoint(String month, BigDecimal income, BigDecimal expense) {}
}
