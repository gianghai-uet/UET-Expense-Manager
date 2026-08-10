package com.expensemanager.service;

import com.expensemanager.model.RecurringExpense;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class BillReminderService {

    /**
     * Quét toàn bộ danh sách RecurringExpense và trả về danh sách thông báo
     * các hóa đơn sắp đến hạn trong vòng maxDays ngày (3-5 ngày).
     */
    public List<String> getUpcomingReminders(List<RecurringExpense> expenses, int maxDays) {
        List<String> reminders = new ArrayList<>();
        LocalDate today = LocalDate.now();

        if (expenses == null || expenses.isEmpty()) {
            return reminders;
        }

        for (RecurringExpense expense : expenses) {
            // Gọi hàm nextDueDate() đã làm từ Issue #8
            LocalDate nextDue = expense.nextDueDate();

            if (nextDue != null) {
                long daysRemaining = ChronoUnit.DAYS.between(today, nextDue);

                // Lọc hóa đơn sắp đến hạn trong vòng 0 -> maxDays ngày
                if (daysRemaining >= 0 && daysRemaining <= maxDays) {
                    String name = (expense.getNote() != null && !expense.getNote().isEmpty())
                            ? expense.getNote() : "Hóa đơn định kỳ";
                    reminders.add(String.format("• Khoản chi: %s - Còn %d ngày nữa đến hạn (%s)",
                            name, daysRemaining, nextDue));
                }
                // Cảnh báo nếu hóa đơn đã quá hạn
                else if (daysRemaining < 0) {
                    String name = (expense.getNote() != null && !expense.getNote().isEmpty())
                            ? expense.getNote() : "Hóa đơn định kỳ";
                    reminders.add(String.format("• Khoản chi: %s - ĐÃ QUÁ HẠN %d ngày! (%s)",
                            name, Math.abs(daysRemaining), nextDue));
                }
            }
        }
        return reminders;
    }
}
