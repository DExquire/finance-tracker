package com.portfolio.finance.service;

import com.portfolio.finance.dto.StatsResponse;
import com.portfolio.finance.dto.TransactionResponse;
import com.portfolio.finance.dto.TransactionRequest;
import com.portfolio.finance.exception.ResourceNotFoundException;
import com.portfolio.finance.model.Account;
import com.portfolio.finance.model.Category;
import com.portfolio.finance.model.Transaction;
import com.portfolio.finance.model.TxType;
import com.portfolio.finance.repo.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    TransactionRepository repo;

    @InjectMocks
    TransactionServiceImpl service;

    @Test
    void getThrowsWhenMissing() {
        when(repo.findById(42L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.get(42L));
    }

    @Test
    void createPersistsAndReturnsResponse() {
        TransactionRequest req = new TransactionRequest(
                "Coffee", new BigDecimal("4.50"), TxType.EXPENSE, Category.FOOD,
                Account.CASH, LocalDate.now(), "Latte");
        when(repo.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        TransactionResponse res = service.create(req);

        assertEquals("Coffee", res.description());
        assertEquals(TxType.EXPENSE, res.type());
        assertEquals(Category.FOOD, res.category());
        assertEquals(new BigDecimal("4.50"), res.amount());
    }

    @Test
    void statsComputeBalanceSavingsRateAndCategoryOrdering() {
        LocalDate now = LocalDate.now();
        List<Transaction> all = List.of(
                new Transaction("Salary", new BigDecimal("2000.00"), TxType.INCOME, Category.SALARY, Account.CHECKING, now, null),
                new Transaction("Rent", new BigDecimal("800.00"), TxType.EXPENSE, Category.HOUSING, Account.CHECKING, now, null),
                new Transaction("Food", new BigDecimal("200.00"), TxType.EXPENSE, Category.FOOD, Account.CARD, now, null)
        );
        when(repo.findAll()).thenReturn(all);

        StatsResponse stats = service.stats();

        assertEquals(new BigDecimal("2000.00"), stats.income());
        assertEquals(new BigDecimal("1000.00"), stats.expenses());
        assertEquals(new BigDecimal("1000.00"), stats.balance());
        // savingsRate = (2000 - 1000) / 2000 = 0.5000
        assertEquals(0, stats.savingsRate().compareTo(new BigDecimal("0.5000")));
        // byCategory: EXPENSE only, descending by total → HOUSING(800) then FOOD(200)
        assertEquals(2, stats.byCategory().size());
        assertEquals(Category.HOUSING, stats.byCategory().get(0).category());
        assertEquals(Category.FOOD, stats.byCategory().get(1).category());
        // monthly window is always 6 points
        assertEquals(6, stats.monthly().size());
    }

    @Test
    void deleteThrowsWhenMissing() {
        when(repo.existsById(7L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.delete(7L));
    }
}
