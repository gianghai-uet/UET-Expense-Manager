package com.expensemanager.model;

import com.expensemanager.enums.TransactionType;

public class Category {
    private String name;
    private TransactionType type;

    public Category(String name, TransactionType type) {
        // Kiểm tra tính hợp lệ của dữ liệu đầu vào để bảo vệ hệ thống.
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên danh mục không được để trống.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Loại giao dịch không được để trống.");
        }

        this.name = name.trim();
        this.type = type;
    }

    // Lấy tên của danh mục.
    public String getName() {
        return name;
    }

    // Lấy phân loại của danh mục (Thu hoặc Chi).
    public TransactionType getType() {
        return type;
    }

    // Hàm tiện ích để hiển thị chữ "Thu" hoặc "Chi" lên bảng thay vì tiếng Anh.
    public String getTypeName() {
        return type == TransactionType.INCOME ? "Thu" : "Chi";
    }
}