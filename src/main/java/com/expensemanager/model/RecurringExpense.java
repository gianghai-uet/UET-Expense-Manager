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
        // Đã sửa: Phải dùng getDate() thay vì gọi trực tiếp biến date của lớp cha[cite: 3].
        if (getDate() == null) return null;

        LocalDate today = LocalDate.now();
        LocalDate next = getDate();

        // Nếu ngày gốc đã ở tương lai (chưa tới hạn lần đầu), giữ nguyên
        if (next.isAfter(today) || next.isEqual(today)) {
            return next;
        }

        // Nếu đã quá hạn, cộng dồn từng chu kỳ cho tới khi ra ngày tương lai gần nhất
        while (!next.isAfter(today)) {
            switch (period) {
                case DAILY:   next = next.plusDays(1);   break;
                case WEEKLY:  next = next.plusWeeks(1);  break;
                case MONTHLY: next = next.plusMonths(1); break;
                case YEARLY:  next = next.plusYears(1);  break;
                default: return next;
            }
        }
        return next;
    }

    // Ghi đè phương thức hiển thị chuỗi để bổ sung thêm thông tin về chu kỳ lặp.
    @Override
    public String toString() {
        return super.toString() + " (Chu kỳ: " + period + " - Hạn tiếp theo vào: " + nextDueDate() + ")";
    }
}