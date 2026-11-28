package com.portfolio.finance.model;

/** Direction of a transaction. The stored amount is always a positive magnitude;
 *  the sign (money in / out) is derived from this type. */
public enum TxType {
    INCOME,
    EXPENSE
}
