package com.expensemanager.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class WalletTest {

    @Test
    public void testDepositCashWallet() {
        CashWallet wallet = new CashWallet("1", "Ví tiền mặt", 1000000);
        wallet.deposit(500000);
        assertEquals(1500000, wallet.getBalance());
    }

    @Test
    public void testWithdrawCashWalletSuccess() {
        CashWallet wallet = new CashWallet("1", "Ví tiền mặt", 1000000);
        boolean success = wallet.withdraw(300000);
        assertTrue(success);
        assertEquals(700000, wallet.getBalance());
    }

    @Test
    public void testWithdrawCashWalletOverBalance() {
        CashWallet wallet = new CashWallet("1", "Ví tiền mặt", 500000);
        boolean success = wallet.withdraw(800000);
        assertFalse(success);
        assertEquals(500000, wallet.getBalance());
    }

    @Test
    public void testBankAccountFeeLogic() {
        BankAccount bank = new BankAccount("2", "Tài khoản TPBank", 2000000, 11000);
        boolean success = bank.withdraw(1000000);
        assertTrue(success);
        assertEquals(989000, bank.getBalance());
    }

    @Test
    public void testBankAccountInsufficientBalanceWithFee() {
        BankAccount bank = new BankAccount("2", "Tài khoản TPBank", 1000000, 11000);
        boolean success = bank.withdraw(1000000);
        assertFalse(success);
        assertEquals(1000000, bank.getBalance());
    }
}
