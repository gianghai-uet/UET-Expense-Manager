package com.expensemanager.model;

public class BankAccount extends Wallet {
    public BankAccount(String name, double balance) {
        super(name, balance);
    }

    @Override
    public void deposit(double amount) {
        setBalance(getBalance() + amount);
    }

    @Override
    public void withdraw(double amount) throws Exception {
        if (getBalance() < amount) {
            throw new Exception("Số dư trong tài khoản ngân hàng không đủ!");
        }
        setBalance(getBalance() - amount);
    }
}