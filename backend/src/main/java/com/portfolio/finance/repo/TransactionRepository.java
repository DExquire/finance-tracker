package com.portfolio.finance.repo;

import com.portfolio.finance.model.Account;
import com.portfolio.finance.model.Category;
import com.portfolio.finance.model.Transaction;
import com.portfolio.finance.model.TxType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Filtered, paged search. Every filter is optional (null = ignore). Free-text {@code q}
     * matches the description or note. Ordering is baked into the query (newest first),
     * so the {@link Pageable} must carry page/size only — no sort property — to avoid a
     * duplicated ORDER BY clause.
     */
    @Query("""
            select t from Transaction t
            where (:type is null or t.type = :type)
              and (:category is null or t.category = :category)
              and (:account is null or t.account = :account)
              and (:from is null or t.date >= :from)
              and (:to is null or t.date <= :to)
              and (:q is null or (
                   lower(t.description) like lower(concat('%', :q, '%'))
                or lower(coalesce(t.note, '')) like lower(concat('%', :q, '%'))
              ))
            order by t.date desc, t.id desc
            """)
    Page<Transaction> search(@Param("type") TxType type,
                             @Param("category") Category category,
                             @Param("account") Account account,
                             @Param("q") String q,
                             @Param("from") LocalDate from,
                             @Param("to") LocalDate to,
                             Pageable pageable);
}
