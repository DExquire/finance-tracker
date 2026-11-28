package com.portfolio.finance.config;

import com.portfolio.finance.model.Account;
import com.portfolio.finance.model.Category;
import com.portfolio.finance.model.Transaction;
import com.portfolio.finance.model.TxType;
import com.portfolio.finance.repo.TransactionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Seeds demo data for the in-memory dev profile only.
 *  Under the "postgres" profile the data is seeded by Flyway (V2__seed_transactions.sql).
 *  Spreads ~36 transactions over the last 6 months: a recurring monthly salary plus
 *  varied expenses across every category and account, so the dashboard looks real. */
@Configuration
@Profile("dev")
public class DataSeeder {

    @Bean
    CommandLineRunner seed(TransactionRepository repo) {
        return args -> {
            if (repo.count() > 0) return;

            List<Transaction> tx = new ArrayList<>();

            // Recurring monthly salary (INCOME) for each of the last 6 months.
            for (int m = 5; m >= 0; m--) {
                tx.add(new Transaction("Monthly salary", new BigDecimal("3200.00"),
                        TxType.INCOME, Category.SALARY, Account.CHECKING, date(m, 1), "Employer payroll"));
            }

            // A couple of extra income events.
            tx.add(new Transaction("Freelance project", new BigDecimal("640.00"),
                    TxType.INCOME, Category.OTHER, Account.CHECKING, date(4, 18), "Side gig"));
            tx.add(new Transaction("Tax refund", new BigDecimal("210.50"),
                    TxType.INCOME, Category.OTHER, Account.SAVINGS, date(2, 9), "Annual refund"));

            // --- Month 5 ago ---
            tx.add(new Transaction("Rent", new BigDecimal("1150.00"), TxType.EXPENSE, Category.HOUSING, Account.CHECKING, date(5, 3), "Apartment"));
            tx.add(new Transaction("Supermarket", new BigDecimal("86.40"), TxType.EXPENSE, Category.FOOD, Account.CARD, date(5, 6), "Weekly groceries"));
            tx.add(new Transaction("Metro pass", new BigDecimal("59.00"), TxType.EXPENSE, Category.TRANSPORT, Account.CARD, date(5, 7), "Monthly pass"));
            tx.add(new Transaction("Electricity bill", new BigDecimal("72.30"), TxType.EXPENSE, Category.UTILITIES, Account.CHECKING, date(5, 12), null));
            tx.add(new Transaction("Cinema night", new BigDecimal("24.00"), TxType.EXPENSE, Category.ENTERTAINMENT, Account.CASH, date(5, 20), "Weekend"));

            // --- Month 4 ago ---
            tx.add(new Transaction("Rent", new BigDecimal("1150.00"), TxType.EXPENSE, Category.HOUSING, Account.CHECKING, date(4, 3), "Apartment"));
            tx.add(new Transaction("Pharmacy", new BigDecimal("31.90"), TxType.EXPENSE, Category.HEALTH, Account.CARD, date(4, 8), "Prescription"));
            tx.add(new Transaction("Clothing store", new BigDecimal("129.99"), TxType.EXPENSE, Category.SHOPPING, Account.CARD, date(4, 11), "New jacket"));
            tx.add(new Transaction("Groceries", new BigDecimal("64.10"), TxType.EXPENSE, Category.FOOD, Account.CARD, date(4, 15), "Midweek shop"));
            tx.add(new Transaction("Fuel", new BigDecimal("58.75"), TxType.EXPENSE, Category.TRANSPORT, Account.CARD, date(4, 22), "Fill-up"));

            // --- Month 3 ago ---
            tx.add(new Transaction("Rent", new BigDecimal("1150.00"), TxType.EXPENSE, Category.HOUSING, Account.CHECKING, date(3, 3), "Apartment"));
            tx.add(new Transaction("Internet bill", new BigDecimal("39.99"), TxType.EXPENSE, Category.UTILITIES, Account.CHECKING, date(3, 10), "Fibre"));
            tx.add(new Transaction("Restaurant dinner", new BigDecimal("52.80"), TxType.EXPENSE, Category.FOOD, Account.CARD, date(3, 14), "Birthday"));
            tx.add(new Transaction("Streaming subscription", new BigDecimal("15.99"), TxType.EXPENSE, Category.ENTERTAINMENT, Account.CARD, date(3, 17), "Monthly"));
            tx.add(new Transaction("Gym membership", new BigDecimal("29.00"), TxType.EXPENSE, Category.HEALTH, Account.CHECKING, date(3, 25), null));

            // --- Month 2 ago ---
            tx.add(new Transaction("Rent", new BigDecimal("1150.00"), TxType.EXPENSE, Category.HOUSING, Account.CHECKING, date(2, 3), "Apartment"));
            tx.add(new Transaction("Supermarket", new BigDecimal("91.20"), TxType.EXPENSE, Category.FOOD, Account.CARD, date(2, 6), "Weekly groceries"));
            tx.add(new Transaction("Taxi", new BigDecimal("18.50"), TxType.EXPENSE, Category.TRANSPORT, Account.CASH, date(2, 13), "Late night"));
            tx.add(new Transaction("Electronics", new BigDecimal("199.00"), TxType.EXPENSE, Category.SHOPPING, Account.CARD, date(2, 19), "Headphones"));
            tx.add(new Transaction("Water bill", new BigDecimal("28.40"), TxType.EXPENSE, Category.UTILITIES, Account.CHECKING, date(2, 24), null));

            // --- Month 1 ago ---
            tx.add(new Transaction("Rent", new BigDecimal("1150.00"), TxType.EXPENSE, Category.HOUSING, Account.CHECKING, date(1, 3), "Apartment"));
            tx.add(new Transaction("Groceries", new BigDecimal("77.65"), TxType.EXPENSE, Category.FOOD, Account.CARD, date(1, 9), "Weekly shop"));
            tx.add(new Transaction("Concert tickets", new BigDecimal("89.00"), TxType.EXPENSE, Category.ENTERTAINMENT, Account.CARD, date(1, 16), "Live show"));
            tx.add(new Transaction("Dentist", new BigDecimal("120.00"), TxType.EXPENSE, Category.HEALTH, Account.CHECKING, date(1, 21), "Check-up"));
            tx.add(new Transaction("Bus ticket", new BigDecimal("12.00"), TxType.EXPENSE, Category.TRANSPORT, Account.CASH, date(1, 27), null));

            // --- Current month ---
            tx.add(new Transaction("Rent", new BigDecimal("1150.00"), TxType.EXPENSE, Category.HOUSING, Account.CHECKING, date(0, 3), "Apartment"));
            tx.add(new Transaction("Supermarket", new BigDecimal("83.10"), TxType.EXPENSE, Category.FOOD, Account.CARD, date(0, 5), "Weekly groceries"));
            tx.add(new Transaction("Phone bill", new BigDecimal("22.00"), TxType.EXPENSE, Category.UTILITIES, Account.CHECKING, date(0, 8), "Mobile plan"));
            tx.add(new Transaction("Coffee shop", new BigDecimal("9.60"), TxType.EXPENSE, Category.FOOD, Account.CASH, date(0, 10), "Flat white"));
            tx.add(new Transaction("Online course", new BigDecimal("49.00"), TxType.EXPENSE, Category.OTHER, Account.CARD, date(0, 12), "Self-study"));

            repo.saveAll(tx);
        };
    }

    /** A date {@code monthsAgo} months before today, on the given day (clamped to month length). */
    private static LocalDate date(int monthsAgo, int day) {
        LocalDate month = LocalDate.now().minusMonths(monthsAgo);
        return month.withDayOfMonth(Math.min(day, month.lengthOfMonth()));
    }
}
