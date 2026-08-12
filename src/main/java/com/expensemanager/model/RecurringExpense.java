package com.expensemanager.model;

import com.expensemanager.enums.Period;
import java.time.LocalDate;

public class RecurringExpense extends Expense {
    private Period period;

    public RecurringExpense(String id, double amount, LocalDate date, String note, String category, String wallet, String paymentMethod, Period period) {
        super(id, amount, date, note, category, wallet, paymentMethod);
        // Kiểm tra để đảm bảo chu kỳ lặp lại không bị bỏ trống.
        if (period == null) {
            throw new IllegalArgumentException("Chu kỳ lặp lại không được để trống.");
        }
        this.period = period;
    }

    public RecurringExpense(String id, double amount, String currency, LocalDate date, String note, String category, String wallet, String paymentMethod, Period period) {
        super(id, amount, currency, date, note, category, wallet, paymentMethod);
        // Bảo vệ dữ liệu đầu vào cho constructor có ngoại tệ.
        if (period == null) {
            throw new IllegalArgumentException("Chu kỳ lặp lại không được để trống.");
        }
        this.period = period;
    }

    // Lấy chu kỳ lặp lại của khoản chi (Hằng ngày, Hằng tuần...).
    public Period getPeriod() {
        return period;
    }

    // Tính toán ngày đến hạn tiếp theo dựa trên chu kỳ đã chọn.
    public LocalDate nextDueDate() {
        if (getDate() == null) {
            return null;
        }

        switch (period) {
            case DAILY:
                return getDate().plusDays(1);
            case WEEKLY:
                return getDate().plusWeeks(1);
            case MONTHLY:
                return getDate().plusMonths(1);
            case YEARLY:
                return getDate().plusYears(1);
            default:
                return getDate();
        }
    }

    // Ghi đè phương thức hiển thị chuỗi để bổ sung thêm thông tin về chu kỳ lặp.
    @Override
    public String toString() {
        return super.toString() + " (Chu kỳ: " + period + " - Hạn tiếp theo vào: " + nextDueDate() + ")";
    }
}