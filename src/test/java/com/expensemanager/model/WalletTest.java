package com.expensemanager.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class WalletTest {

    @Test
    public void testDepositCashWallet() {
        CashWallet wallet = new CashWallet("Ví tiền mặt", 1000000);
        wallet.deposit(500000);
        assertEquals(1500000, wallet.getBalance());
    }

    @Test
    public void testWithdrawCashWalletSuccess() throws Exception {
        CashWallet wallet = new CashWallet("Ví tiền mặt", 1000000);
        wallet.withdraw(300000);
        assertEquals(700000, wallet.getBalance());
    }

    @Test
    public void testWithdrawCashWalletOverBalance() {
        CashWallet wallet = new CashWallet("Ví tiền mặt", 500000);
        Exception exception = assertThrows(Exception.class, () -> {
            wallet.withdraw(800000);
        });
        assertEquals("Số dư trong ví tiền mặt không đủ để chi tiêu!", exception.getMessage());
    }

    @Test
    public void testBankAccountDeposit() {
        BankAccount bank = new BankAccount("Tài khoản TPBank", 2000000);
        bank.deposit(500000);
        assertEquals(2500000, bank.getBalance());
    }

    @Test
    public void testBankAccountInsufficientBalance() {
        BankAccount bank = new BankAccount("Tài khoản TPBank", 1000000);
        assertThrows(Exception.class, () -> {
            bank.withdraw(1500000);
        });
        assertEquals(1000000, bank.getBalance());
    }
}