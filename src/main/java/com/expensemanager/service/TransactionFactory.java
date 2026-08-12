package com.expensemanager.service;

import com.expensemanager.enums.TransactionType;
import com.expensemanager.model.Expense;
import com.expensemanager.model.Income;
import com.expensemanager.model.Transaction;
import java.time.LocalDate;

public class TransactionFactory {

    public static Transaction create(TransactionType type, String id, double amount, LocalDate date,
                                     String note, String category, String wallet, String extraField) {
        // Kiểm tra loại giao dịch không được để trống để bảo vệ hệ thống.
        if (type == null) {
            throw new IllegalArgumentException("Loại giao dịch không được để trống.");
        }

        // Sử dụng cấu trúc switch hiện đại để sinh ra đối tượng tương ứng.
        return switch (type) {
            case INCOME -> new Income(id, amount, date, note, category, wallet, extraField);
            case EXPENSE -> new Expense(id, amount, date, note, category, wallet, extraField);
        };
    }

    public static Transaction create(TransactionType type, String id, double amount, String currency,
                                     LocalDate date, String note, String category, String wallet, String extraField) {
        // Chặn lỗi ngay từ đầu nếu loại giao dịch bị bỏ trống.
        if (type == null) {
            throw new IllegalArgumentException("Loại giao dịch không được để trống.");
        }

        // Phân nhánh tạo đối tượng dành riêng cho các giao dịch có sử dụng ngoại tệ.
        return switch (type) {
            case INCOME -> new Income(id, amount, currency, date, note, category, wallet, extraField);
            case EXPENSE -> new Expense(id, amount, currency, date, note, category, wallet, extraField);
        };
    }
}