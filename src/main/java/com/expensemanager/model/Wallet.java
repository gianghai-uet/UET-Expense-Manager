package com.expensemanager.model;

/**
 * Lớp trừu tượng định nghĩa cấu trúc chung cho các loại Ví/Tài khoản.
 */
public abstract class Wallet {
    // Đảm bảo tính đóng gói bằng private
    private String name;
    private double balance;

    public Wallet(String name, double balance) {
        this.name = name;
        this.balance = balance;
    }

    // Các Getter và Setter
    public String getName() {
        return name;
    }

    public double getBalance() {
        return balance;
    }

    protected void setBalance(double balance) {
        this.balance = balance;
    }

    // Các phương thức trừu tượng bắt buộc các lớp con (CashWallet, BankAccount...) phải tự triển khai
    public abstract void deposit(double amount);

    public abstract void withdraw(double amount) throws Exception;

    @Override
    public String toString() {
        return String.format("Ví: %s | Số dư: %,.0f VND", name, balance);
    }
}