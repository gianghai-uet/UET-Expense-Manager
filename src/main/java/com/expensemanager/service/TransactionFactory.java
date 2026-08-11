package com.expensemanager.service;

import com.expensemanager.enums.TransactionType;
import com.expensemanager.model.Expense;
import com.expensemanager.model.Income;
import com.expensemanager.model.Transaction;
import java.time.LocalDate;

public class TransactionFactory {
    public static Transaction create(TransactionType type, String id, double amount, LocalDate date,
                                     String note, String category, String wallet,
                                     String extraField) {
        return switch (type) {
            case INCOME -> new Income(id, amount, date, note, category, wallet, extraField);
            case EXPENSE -> new Expense(id, amount, date, note, category, wallet, extraField);
        };
    }

    public static Transaction create(TransactionType type, String id, double amount, String currency,
                                     LocalDate date, String note, String category, String wallet,
                                     String extraField) {
        return switch (type) {
            case INCOME -> new Income(id, amount, currency, date, note, category, wallet, extraField);
            case EXPENSE -> new Expense(id, amount, currency, date, note, category, wallet, extraField);
        };
    }
}