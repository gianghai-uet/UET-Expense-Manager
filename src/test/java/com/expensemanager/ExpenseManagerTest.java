package com.expensemanager;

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
        list.add(new Transaction("1", 100000, LocalDate.now(), "Ăn uống", "EXPENSE"));
        manager.setTransactions(list);

        assertEquals(1, manager.getTransactions().size());
    }

    @Test
    public void testTotalIncomeCalculation() {
        List<Transaction> list = new ArrayList<>();
        list.add(new Transaction("1", 5000000, LocalDate.now(), "Lương", "INCOME"));
        list.add(new Transaction("2", 1000000, LocalDate.now(), "Thưởng", "INCOME"));
        manager.setTransactions(list);

        double totalIncome = manager.getTransactions().stream()
                .filter(t -> "INCOME".equalsIgnoreCase(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        assertEquals(6000000, totalIncome);
    }

    @Test
    public void testTotalExpenseCalculation() {
        List<Transaction> list = new ArrayList<>();
        list.add(new Transaction("1", 200000, LocalDate.now(), "Tiền điện", "EXPENSE"));
        list.add(new Transaction("2", 300000, LocalDate.now(), "Tiền mạng", "EXPENSE"));
        manager.setTransactions(list);

        double totalExpense = manager.getTransactions().stream()
                .filter(t -> "EXPENSE".equalsIgnoreCase(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        assertEquals(500000, totalExpense);
    }
}
