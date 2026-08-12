package com.expensemanager.model;

public class CashWallet extends Wallet {

    public CashWallet(String name, double balance) {
        super(name, balance);
    }

    @Override
    public void deposit(double amount) {
        // Đảm bảo số tiền nạp vào ví tiền mặt luôn là một số dương hợp lệ.
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền nạp vào ví phải lớn hơn 0.");
        }
        setBalance(getBalance() + amount);
    }

    @Override
    public void withdraw(double amount) throws IllegalArgumentException {
        // Chặn các giao dịch rút số tiền âm hoặc bằng không.
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền rút khỏi ví phải lớn hơn 0.");
        }

        // Chặn giao dịch nếu ví tiền mặt không còn đủ tiền chi trả.
        if (getBalance() < amount) {
            throw new IllegalArgumentException("Số dư trong ví tiền mặt không đủ để chi tiêu!");
        }

        // Thực hiện trừ tiền khỏi hệ thống.
        setBalance(getBalance() - amount);
    }
}