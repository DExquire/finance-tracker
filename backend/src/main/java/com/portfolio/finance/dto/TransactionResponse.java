package com.portfolio.finance.dto;

import com.portfolio.finance.model.Account;
import com.portfolio.finance.model.Category;
import com.portfolio.finance.model.TxType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** Outgoing representation of a transaction. */
public record TransactionResponse(
        Long id,
        String description,
        BigDecimal amount,
        TxType type,
        Category category,
        Account account,
        LocalDate date,
        String note,
        Instant createdAt,
        Instant updatedAt
) {}
