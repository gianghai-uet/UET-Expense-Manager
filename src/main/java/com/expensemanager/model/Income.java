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

    // Lấy nguồn gốc của khoản thu nhập.
    public String getSource() {
        return source;
    }

    // Ghi đè phương thức để xác định đây là loại giao dịch Thu.
    @Override
    public TransactionType getType() {
        return TransactionType.INCOME;
    }

    // Trả về số tiền mang dấu dương để phục vụ cho việc tính toán tổng số dư tự động.
    @Override
    public double getSignedAmount() {
        return getAmount();
    }

    // Hiển thị thông tin chi tiết của khoản thu dưới dạng chuỗi văn bản.
    @Override
    public String toString() {
        return super.toString() + " | Nguồn thu: " + source;
    }
}