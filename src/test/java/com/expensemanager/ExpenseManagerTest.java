package com.expensemanager;

import com.expensemanager.model.Expense;
import com.expensemanager.model.Income;
import com.expensemanager.model.Transaction;
import com.expensemanager.service.ExpenseManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ExpenseManagerTest {
    private ExpenseManager manager;

    @BeforeEach
    public void setUp() {
        manager = ExpenseManager.getInstance();
        manager.setTransactions(new ArrayList<>());
    }

    @Test
    public void testEmptyTransactionList() {
        List<Transaction> list = manager.getTransactions();
        assertNotNull(list);
        assertTrue(list.isEmpty());
    }

    @Test
    public void testSetTransactions() {
        List<Transaction> list = new ArrayList<>();
        list.add(new Expense("1", 100000, LocalDate.now(), "Ăn trưa", "Ăn uống", "Ví chính", "Tiền mặt"));
        manager.setTransactions(list);
        assertEquals(1, manager.getTransactions().size());
    }

    @Test
    public void testTotalIncomeCalculation() {
        List<Transaction> list = new ArrayList<>();
        list.add(new Income("1", 5000000, LocalDate.now(), "Lương tháng", "Lương", "Ví chính", "Công ty"));
        list.add(new Income("2", 1000000, LocalDate.now(), "Thưởng dự án", "Thưởng", "Ví chính", "Công ty"));
        manager.setTransactions(list);

        double totalIncome = manager.getTransactions().stream()
                .filter(t -> t instanceof Income)
                .mapToDouble(Transaction::getAmount)
                .sum();
        assertEquals(6000000, totalIncome);
    }

    @Test
    public void testTotalExpenseCalculation() {
        List<Transaction> list = new ArrayList<>();
        list.add(new Expense("1", 200000, LocalDate.now(), "Tiền điện", "Hóa đơn", "Ví chính", "Chuyển khoản"));
        list.add(new Expense("2", 300000, LocalDate.now(), "Tiền mạng", "Hóa đơn", "Ví chính", "Chuyển khoản"));
        manager.setTransactions(list);

        double totalExpense = manager.getTransactions().stream()
                .filter(t -> t instanceof Expense)
                .mapToDouble(Transaction::getAmount)
                .sum();
        assertEquals(500000, totalExpense);
    }
}