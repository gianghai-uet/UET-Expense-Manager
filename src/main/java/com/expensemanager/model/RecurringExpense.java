package com.expensemanager.model;

import com.expensemanager.enums.Period;
import java.time.LocalDate;

public class RecurringExpense extends Expense {
    private Period period;

    public RecurringExpense(String id, double amount, LocalDate date, String note, String category, String wallet, String paymentMethod, Period period) {
        super(id, amount, date, note, category, wallet, paymentMethod);
        this.period = period;
    }

    public RecurringExpense(String id, double amount, String currency, LocalDate date, String note, String category, String wallet, String paymentMethod, Period period) {
        super(id, amount, currency, date, note, category, wallet, paymentMethod);
        this.period = period;
    }

    public Period getPeriod() { return period; }

    public LocalDate nextDueDate() {
        // Đã sửa: Phải dùng getDate() thay vì gọi trực tiếp biến date của lớp cha[cite: 3].
        if (getDate() == null) return null;
        switch (period) {
            case DAILY:   return getDate().plusDays(1);
            case WEEKLY:  return getDate().plusWeeks(1);
            case MONTHLY: return getDate().plusMonths(1);
            case YEARLY:  return getDate().plusYears(1);
            default:      return getDate();
        }
    }

    @Override
    public String toString() {
        return super.toString() + " (Chu kỳ: " + period + " - Hạn tiếp theo vào: " + nextDueDate() + ")";
    }
}