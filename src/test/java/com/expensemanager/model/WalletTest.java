package com.expensemanager.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class WalletTest {
    private Wallet wallet;

    @BeforeEach
    void setUp() {
        wallet = new Wallet("W1", "Ví chính", 1000.0);
    }

    @Test
    void testDeposit() {
        wallet.deposit(500.0);
        assertEquals(1500.0, wallet.getBalance());
    }

    @Test
    void testWithdrawSuccess() {
        boolean result = wallet.withdraw(300.0);
        assertTrue(result);
        assertEquals(700.0, wallet.getBalance());
    }

    @Test
    void testWithdrawFailed() {
        boolean result = wallet.withdraw(1500.0);
        assertFalse(result);
        assertEquals(1000.0, wallet.getBalance());
    }
}
