package com.portfolio.finance.dto;

import com.portfolio.finance.model.Account;
import com.portfolio.finance.model.Category;
import com.portfolio.finance.model.TxType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Incoming payload for creating/updating a transaction (API-first, validated). */
public record TransactionRequest(
        @NotBlank @Size(max = 160) String description,
        @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal amount,
        @NotNull TxType type,
        @NotNull Category category,
        @NotNull Account account,
        @NotNull LocalDate date,
        @Size(max = 500) String note
) {}
