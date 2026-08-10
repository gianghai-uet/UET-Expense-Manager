package com.expensemanager.model;

import com.expensemanager.enums.TransactionType;

public class Category {
    private String name;
    private TransactionType type;

    public Category(String name, TransactionType type) {
        this.name = name;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public TransactionType getType() {
        return type;
    }

    // Hàm tiện ích để hiển thị chữ "Thu" hoặc "Chi" lên bảng thay vì tiếng Anh
    public String getTypeName() {
        return type == TransactionType.INCOME ? "Thu" : "Chi";
    }
}