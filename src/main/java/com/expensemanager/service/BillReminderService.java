package com.expensemanager.service;

import com.expensemanager.model.RecurringExpense;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class BillReminderService {

    // Khai báo hằng số cho tên mặc định để tránh việc gõ lặp đi lặp lại một chuỗi.
    private static final String DEFAULT_NAME = "Hóa đơn định kỳ";

    /**
     * Quét toàn bộ danh sách RecurringExpense và trả về danh sách thông báo
     * các hóa đơn sắp đến hạn trong vòng maxDays ngày.
     */
    public List<String> getUpcomingReminders(List<RecurringExpense> expenses, int maxDays) {
        List<String> reminders = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // Kiểm tra dữ liệu đầu vào để bảo vệ vòng lặp khỏi lỗi NullPointerException.
        if (expenses == null || expenses.isEmpty()) {
            return reminders;
        }

        for (RecurringExpense expense : expenses) {
            LocalDate nextDue = expense.nextDueDate();

            // Bỏ qua và xét giao dịch tiếp theo nếu khoản chi này không có ngày đến hạn.
            if (nextDue == null) {
                continue;
            }

            long daysRemaining = ChronoUnit.DAYS.between(today, nextDue);

            // Xử lý chuỗi tên hiển thị, nếu người dùng không ghi chú thì dùng tên mặc định.
            String expenseName = (expense.getNote() != null && !expense.getNote().trim().isEmpty())
                    ? expense.getNote().trim() : DEFAULT_NAME;

            // Lọc và định dạng thông báo cho các hóa đơn sắp đến hạn.
            if (daysRemaining >= 0 && daysRemaining <= maxDays) {
                reminders.add(String.format("• Khoản chi: %s - Còn %d ngày nữa đến hạn (%s)",
                        expenseName, daysRemaining, nextDue));
            }
            // Phát ra cảnh báo khẩn cấp nếu hóa đơn đã bị trễ hạn thanh toán.
            else if (daysRemaining < 0) {
                reminders.add(String.format("• Khoản chi: %s - ĐÃ QUÁ HẠN %d ngày! (%s)",
                        expenseName, Math.abs(daysRemaining), nextDue));
            }
        }
        return reminders;
    }
}