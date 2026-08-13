package com.expensemanager.service;

import com.expensemanager.model.BankAccount;
import com.expensemanager.model.CashWallet;
import com.expensemanager.model.Wallet;

public class WalletFactory {

    public static Wallet create(String type, String name, double balance) {
        // Ngăn chặn việc truyền vào loại ví rỗng gây sập ứng dụng.
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Loại ví không được để trống.");
        }

        // Cắt khoảng trắng thừa và chuyển thành chữ in hoa để khớp với các lựa chọn.
        return switch (type.trim().toUpperCase()) {
            case "CASH" -> new CashWallet(name, balance);
            case "BANK", "BANK_ACCOUNT" -> new BankAccount(name, balance);
            default -> throw new IllegalArgumentException("Loại ví không hợp lệ: " + type);
        };
    }
}