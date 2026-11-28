package com.portfolio.finance.mapper;

import com.portfolio.finance.dto.TransactionRequest;
import com.portfolio.finance.dto.TransactionResponse;
import com.portfolio.finance.model.Transaction;

/** Maps between the Transaction entity and its API DTOs. */
public final class TransactionMapper {

    private TransactionMapper() {}

    public static TransactionResponse toResponse(Transaction t) {
        return new TransactionResponse(
                t.getId(), t.getDescription(), t.getAmount(), t.getType(),
                t.getCategory(), t.getAccount(), t.getDate(), t.getNote(),
                t.getCreatedAt(), t.getUpdatedAt()
        );
    }

    public static Transaction toEntity(TransactionRequest r) {
        Transaction t = new Transaction();
        apply(t, r);
        return t;
    }

    public static void apply(Transaction t, TransactionRequest r) {
        t.setDescription(r.description());
        t.setAmount(r.amount());
        t.setType(r.type());
        t.setCategory(r.category());
        t.setAccount(r.account());
        t.setDate(r.date());
        t.setNote(r.note());
    }
}
