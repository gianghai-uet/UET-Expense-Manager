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

    // Lấy phương thức thanh toán của khoản chi.
    public String getPaymentMethod() {
        return paymentMethod;
    }

    // Ghi đè phương thức để xác định đây là loại giao dịch Chi.
    @Override
    public TransactionType getType() {
        return TransactionType.EXPENSE;
    }

    // Trả về số tiền mang dấu âm để phục vụ cho việc tính toán tổng số dư tự động.
    @Override
    public double getSignedAmount() {
        return -getAmount();
    }

    // Hiển thị thông tin chi tiết của khoản chi dưới dạng chuỗi văn bản.
    @Override
    public String toString() {
        return super.toString() + " | Phương thức: " + paymentMethod;
    }

    // Hàm tích hợp kiểm tra vượt ngân sách theo yêu cầu Issue #5.
    public boolean isBudgetExceeded(Budget budget, double currentTotalSpent) {
        // Nếu danh mục này chưa được thiết lập ngân sách thì mặc định là an toàn.
        if (budget == null) {
            return false;
        }

        // Tính tổng tiền chi tiêu sau khi cộng thêm khoản chi hiện tại.
        double newTotalSpent = currentTotalSpent + this.getAmount();

        // Trả về kết quả so sánh với hạn mức ngân sách.
        return budget.isExceeded(newTotalSpent);
    }
}