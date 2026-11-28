package com.portfolio.finance.web;

import com.portfolio.finance.dto.PageResponse;
import com.portfolio.finance.dto.StatsResponse;
import com.portfolio.finance.dto.TransactionRequest;
import com.portfolio.finance.dto.TransactionResponse;
import com.portfolio.finance.model.Account;
import com.portfolio.finance.model.Category;
import com.portfolio.finance.model.TxType;
import com.portfolio.finance.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/transactions")
@Tag(name = "Transactions", description = "Personal finance transactions and statistics")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List transactions (paged, filterable by type/category/account/date range and free-text query)")
    public PageResponse<TransactionResponse> list(
            @RequestParam(required = false) TxType type,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) Account account,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @PageableDefault(size = 20) Pageable pageable) {
        return service.list(type, category, account, q, from, to, pageable);
    }

    @GetMapping("/stats")
    @Operation(summary = "Aggregate dashboard statistics (balance, income, expenses, savings rate, by-category, monthly)")
    public StatsResponse stats() {
        return service.stats();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single transaction by id")
    public TransactionResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a transaction")
    public TransactionResponse create(@Valid @RequestBody TransactionRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing transaction")
    public TransactionResponse update(@PathVariable Long id, @Valid @RequestBody TransactionRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a transaction")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
