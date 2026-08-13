package com.expensemanager.model;

public class BankAccount extends Wallet {

    public BankAccount(String name, double balance) {
        super(name, balance);
    }

    @Override
    public void deposit(double amount) {
        // Lập trình phòng thủ: Kiểm tra số tiền nạp phải lớn hơn 0 để tránh lỗi logic.
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền nạp vào tài khoản ngân hàng phải lớn hơn 0.");
        }
        setBalance(getBalance() + amount);
    }

    @Override
    public void withdraw(double amount) throws IllegalArgumentException {
        // Kiểm tra tính hợp lệ của số tiền trước khi cho phép rút.
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền rút phải lớn hơn 0.");
        }

        // Kiểm tra xem tài khoản có đủ tiền để thực hiện giao dịch hay không.
        if (getBalance() < amount) {
            throw new IllegalArgumentException("Số dư trong tài khoản ngân hàng không đủ!");
        }

        // Tiến hành trừ tiền khi mọi điều kiện đã hợp lệ.
        setBalance(getBalance() - amount);
    }
}