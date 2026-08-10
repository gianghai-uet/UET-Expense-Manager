package com.expensemanager.model;

public class CashWallet extends Wallet {
    public CashWallet(String name, double balance) {
        super(name, balance);
    }

    @Override
    public void deposit(double amount) {
        setBalance(getBalance() + amount);
    }

    @Override
    public void withdraw(double amount) throws Exception {
        if (getBalance() < amount) {
            throw new Exception("Số dư trong ví tiền mặt không đủ để chi tiêu!");
        }
        setBalance(getBalance() - amount);
    }
}