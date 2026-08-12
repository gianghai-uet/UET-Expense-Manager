package com.expensemanager.storage;

import com.expensemanager.model.Transaction;
import java.util.List;

/**
 * Giao diện chuẩn hóa các thao tác lưu trữ dữ liệu trong hệ thống.
 */
public interface Storage {
    // Lưu danh sách giao dịch xuống một file cụ thể.
    void save(List<Transaction> transactions, String path);

    // Đọc dữ liệu từ file và trả về danh sách giao dịch.
    List<Transaction> load(String path);
}