package com.expensemanager.model;

import com.expensemanager.enums.TransactionType;
import java.time.LocalDate;

public class Expense extends Transaction {
    private String paymentMethod;

    public Expense(String id, double amount, LocalDate date, String note, String category, String wallet, String paymentMethod) {
        super(id, amount, date, note, category, wallet);
        this.paymentMethod = paymentMethod;
    }

    public Expense(String id, double amount, String currency, LocalDate date, String note, String category, String wallet, String paymentMethod) {
        super(id, amount, currency, date, note, category, wallet);
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentMethod() { return paymentMethod; }

    @Override
    public TransactionType getType() { return TransactionType.EXPENSE; }

    //.,.//
    @Override
    public double getSignedAmount() { return -getAmount(); }

    @Override
    public String toString() {
        return super.toString() + " | Phương thức: " + paymentMethod;
    }

    // Hàm tích hợp kiểm tra vượt ngân sách theo yêu cầu Issue #5 (Đã chuyển vào trong class)
    public boolean isBudgetExceeded(Budget budget, double currentTotalSpent) {
        if (budget == null) {
            return false;
        }
        // Tính tổng tiền chi tiêu sau khi cộng thêm khoản chi này
        double newTotalSpent = currentTotalSpent + this.getAmount();
        return budget.isExceeded(newTotalSpent);
    }
}
