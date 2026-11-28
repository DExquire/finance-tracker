package com.portfolio.finance.service;

import com.portfolio.finance.dto.PageResponse;
import com.portfolio.finance.dto.StatsResponse;
import com.portfolio.finance.dto.StatsResponse.CategoryTotal;
import com.portfolio.finance.dto.StatsResponse.MonthlyPoint;
import com.portfolio.finance.dto.TransactionRequest;
import com.portfolio.finance.dto.TransactionResponse;
import com.portfolio.finance.exception.ResourceNotFoundException;
import com.portfolio.finance.mapper.TransactionMapper;
import com.portfolio.finance.model.Account;
import com.portfolio.finance.model.Category;
import com.portfolio.finance.model.Transaction;
import com.portfolio.finance.model.TxType;
import com.portfolio.finance.repo.TransactionRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private static final int MONTHS_WINDOW = 6;

    private final TransactionRepository repo;

    public TransactionServiceImpl(TransactionRepository repo) {
        this.repo = repo;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> list(TxType type, Category category, Account account,
                                                  String q, LocalDate from, LocalDate to, Pageable pageable) {
        return PageResponse.of(
                repo.search(type, category, account, emptyToNull(q), from, to, pageable)
                        .map(TransactionMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponse get(Long id) {
        return repo.findById(id).map(TransactionMapper::toResponse)
                .orElseThrow(() -> notFound(id));
    }

    @Override
    public TransactionResponse create(TransactionRequest request) {
        Transaction saved = repo.save(TransactionMapper.toEntity(request));
        return TransactionMapper.toResponse(saved);
    }

    @Override
    public TransactionResponse update(Long id, TransactionRequest request) {
        Transaction tx = repo.findById(id).orElseThrow(() -> notFound(id));
        TransactionMapper.apply(tx, request);
        return TransactionMapper.toResponse(repo.save(tx));
    }

    @Override
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw notFound(id);
        }
        repo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public StatsResponse stats() {
        List<Transaction> all = repo.findAll();

        BigDecimal income = sumByType(all, TxType.INCOME);
        BigDecimal expenses = sumByType(all, TxType.EXPENSE);
        BigDecimal balance = income.subtract(expenses);

        BigDecimal savingsRate = income.signum() > 0
                ? balance.divide(income, 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(4);

        List<CategoryTotal> byCategory = byCategory(all);
        List<MonthlyPoint> monthly = monthly(all);

        return new StatsResponse(balance, income, expenses, savingsRate, byCategory, monthly);
    }

    private static BigDecimal sumByType(List<Transaction> all, TxType type) {
        return all.stream()
                .filter(t -> t.getType() == type)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Total expense per category, descending by total (EXPENSE transactions only). */
    private static List<CategoryTotal> byCategory(List<Transaction> all) {
        Map<Category, BigDecimal> totals = new LinkedHashMap<>();
        for (Transaction t : all) {
            if (t.getType() == TxType.EXPENSE) {
                totals.merge(t.getCategory(), t.getAmount(), BigDecimal::add);
            }
        }
        return totals.entrySet().stream()
                .map(e -> new CategoryTotal(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(CategoryTotal::total).reversed())
                .toList();
    }

    /** Income vs. expense for the last {@value #MONTHS_WINDOW} months, oldest first. */
    private static List<MonthlyPoint> monthly(List<Transaction> all) {
        YearMonth current = YearMonth.now();
        YearMonth start = current.minusMonths(MONTHS_WINDOW - 1L);

        Map<YearMonth, BigDecimal[]> buckets = new LinkedHashMap<>();
        for (int i = 0; i < MONTHS_WINDOW; i++) {
            buckets.put(start.plusMonths(i), new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
        }

        for (Transaction t : all) {
            YearMonth ym = YearMonth.from(t.getDate());
            BigDecimal[] bucket = buckets.get(ym);
            if (bucket == null) {
                continue; // outside the window
            }
            if (t.getType() == TxType.INCOME) {
                bucket[0] = bucket[0].add(t.getAmount());
            } else {
                bucket[1] = bucket[1].add(t.getAmount());
            }
        }

        List<MonthlyPoint> points = new ArrayList<>();
        buckets.forEach((ym, v) -> points.add(new MonthlyPoint(ym.toString(), v[0], v[1])));
        return points;
    }

    private static ResourceNotFoundException notFound(Long id) {
        return new ResourceNotFoundException("Transaction " + id + " not found");
    }

    private static String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
