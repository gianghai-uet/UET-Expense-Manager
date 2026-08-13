package com.expensemanager.storage;

import com.expensemanager.model.Transaction;
import java.util.List;

/**
 * Lớp ngữ cảnh đóng vai trò trung gian trong mẫu thiết kế Strategy.
 */
public class StorageContext {
    private Storage strategy;

    public StorageContext(Storage strategy) {
        // Lập trình phòng thủ để đảm bảo chiến lược lưu trữ không bao giờ bị rỗng.
        if (strategy == null) {
            throw new IllegalArgumentException("Chiến lược lưu trữ không được để trống.");
        }
        this.strategy = strategy;
    }

    // Cho phép hệ thống thay đổi chiến lược lưu trữ (CSV, JSON) một cách linh hoạt khi phần mềm đang chạy.
    public void setStrategy(Storage strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Chiến lược lưu trữ mới không được để trống.");
        }
        this.strategy = strategy;
    }

    // Gọi hàm lưu dữ liệu tương ứng với chiến lược đang được cấu hình.
    public void save(List<Transaction> transactions, String path) {
        strategy.save(transactions, path);
    }

    // Gọi hàm nạp dữ liệu tương ứng với chiến lược đang được cấu hình.
    public List<Transaction> load(String path) {
        return strategy.load(path);
    }
}