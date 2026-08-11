package com.expensemanager.service;

import com.expensemanager.model.BankAccount;
import com.expensemanager.model.CashWallet;
import com.expensemanager.model.Wallet;

public class WalletFactory {
    public static Wallet create(String type, String name, double balance) {
        if (type == null) {
            throw new IllegalArgumentException("Loại ví không được để trống!");
        }

        return switch (type.toUpperCase()) {
            case "CASH" -> new CashWallet(name, balance);
            case "BANK", "BANK_ACCOUNT" -> new BankAccount(name, balance);
            default -> throw new IllegalArgumentException("Loại ví không hợp lệ: " + type);
        };
    }
}