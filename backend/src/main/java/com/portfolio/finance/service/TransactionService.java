package com.portfolio.finance.service;

import com.portfolio.finance.dto.PageResponse;
import com.portfolio.finance.dto.StatsResponse;
import com.portfolio.finance.dto.TransactionRequest;
import com.portfolio.finance.dto.TransactionResponse;
import com.portfolio.finance.model.Account;
import com.portfolio.finance.model.Category;
import com.portfolio.finance.model.TxType;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface TransactionService {

    PageResponse<TransactionResponse> list(TxType type, Category category, Account account,
                                           String q, LocalDate from, LocalDate to, Pageable pageable);

    TransactionResponse get(Long id);

    TransactionResponse create(TransactionRequest request);

    TransactionResponse update(Long id, TransactionRequest request);

    void delete(Long id);

    /** Dashboard aggregates: balance, income, expenses, savings rate, by-category and monthly series. */
    StatsResponse stats();
}
