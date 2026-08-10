package com.expensemanager.service;

import com.expensemanager.model.BankAccount;
import com.expensemanager.model.CashWallet;
import com.expensemanager.model.Wallet;

/**
 * FACTORY METHOD PATTERN:
 * Lý do áp dụng: Wallet là lớp trừu tượng, không thể khởi tạo trực tiếp.
 * Việc tạo CashWallet hay BankAccount phụ thuộc vào loại ví người dùng chọn khi
 * tạo mới (ví dụ trên giao diện Combobox "Tiền mặt" / "Ngân hàng"). Nếu để logic
 * "if-else tạo đối tượng" nằm rải rác ở nhiều Controller, code sẽ trùng lặp,
 * khó mở rộng khi thêm loại ví mới sau này (ví dụ EWallet).
 * => Factory Method gom toàn bộ logic khởi tạo Wallet vào MỘT nơi duy nhất,
 *    Controller chỉ cần gọi WalletFactory.create(...) mà không cần biết chi tiết
 *    class con nào được tạo ra bên trong.
 *
 * Lưu ý: Class này CHỈ GỌI LẠI constructor có sẵn của CashWallet/BankAccount,
 * không thay đổi logic gốc của 2 class đó -> không ảnh hưởng tính năng đang chạy.
 * Dùng String làm loại ví (thay vì enum) vì project hiện chưa có WalletType,
 * tránh phát sinh thêm file mới không cần thiết.
 */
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