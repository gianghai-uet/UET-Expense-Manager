package com.expensemanager.model;

import com.expensemanager.enums.TransactionType;
import java.time.LocalDate;

public class Income extends Transaction {
    private String source;

    public Income(String id, double amount, LocalDate date, String note, String category, String wallet, String source) {
        super(id, amount, date, note, category, wallet);
        this.source = source;
    }

    public Income(String id, double amount, String currency, LocalDate date, String note, String category, String wallet, String source) {
        super(id, amount, currency, date, note, category, wallet);
        this.source = source;
    }

    public String getSource() { return source; }

    @Override
    public TransactionType getType() { return TransactionType.INCOME; }

    //.,.//
    @Override
    public double getSignedAmount() { return getAmount(); }

    @Override
    public String toString() {
        return super.toString() + " | Nguồn thu: " + source;
    }
}