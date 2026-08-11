package com.expensemanager;

import com.expensemanager.enums.Period;
import com.expensemanager.model.RecurringExpense;
import com.expensemanager.service.BillReminderService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BillReminderAndEdgeCaseTest {

    @Test
    public void testLeapYearDateHandling() {
        LocalDate leapDate = LocalDate.of(2028, 2, 29);
        LocalDate nextYearDate = leapDate.plusYears(1);

        assertEquals(28, nextYearDate.getDayOfMonth());
        assertEquals(2, nextYearDate.getMonthValue());
    }

    @Test
    public void testRecurringExpenseLeapYearNextDueDate() {
        LocalDate leapDate = LocalDate.of(2024, 2, 29);
        // Đã sửa: Truyền Period.YEARLY trực tiếp vào constructor làm tham số thứ 8
        RecurringExpense expense = new RecurringExpense("1", 500000, leapDate, "Tiền nhà", "EXPENSE", "MainWallet", "CASH", Period.YEARLY);

        LocalDate nextDue = expense.nextDueDate();
        assertNotNull(nextDue);
        assertTrue(nextDue.isAfter(LocalDate.now()));
    }

    @Test
    public void testBillReminderServiceEmptyList() {
        BillReminderService service = new BillReminderService();
        List<String> reminders = service.getUpcomingReminders(new ArrayList<>(), 5);
        assertNotNull(reminders);
        assertTrue(reminders.isEmpty());
    }

    @Test
    public void testBillReminderServiceNullList() {
        BillReminderService service = new BillReminderService();
        List<String> reminders = service.getUpcomingReminders(null, 5);
        assertNotNull(reminders);
        assertTrue(reminders.isEmpty());
    }

    @Test
    public void testBillReminderUpcomingDetection() {
        BillReminderService service = new BillReminderService();
        List<RecurringExpense> list = new ArrayList<>();

        LocalDate dueSoon = LocalDate.now().plusDays(2);
        // Đã sửa: Truyền Period.MONTHLY trực tiếp vào constructor làm tham số thứ 8
        RecurringExpense expense = new RecurringExpense("2", 200000, dueSoon, "Tiền mạng", "EXPENSE", "MainWallet", "CASH", Period.MONTHLY);
        list.add(expense);

        List<String> reminders = service.getUpcomingReminders(list, 5);
        assertEquals(1, reminders.size());
    }
}