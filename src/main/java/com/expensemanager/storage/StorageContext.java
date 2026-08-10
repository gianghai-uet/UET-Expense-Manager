package com.expensemanager.storage;

import com.expensemanager.model.Transaction;
import java.util.List;

/**
 * CONTEXT của Strategy Pattern.
 * Lớp này không tự triển khai logic lưu/đọc, mà ỦY QUYỀN (delegate) toàn bộ
 * công việc cho một Storage strategy cụ thể được gán vào lúc runtime
 * (CsvStorage hoặc JsonStorage). Nhờ vậy, Controller chỉ cần thao tác với
 * StorageContext duy nhất, có thể đổi định dạng lưu trữ bất kỳ lúc nào bằng
 * setStrategy() mà KHÔNG cần sửa code xử lý nghiệp vụ.
 */
public class StorageContext {
    private Storage strategy;

    public StorageContext(Storage strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(Storage strategy) {
        this.strategy = strategy;
    }

    public void save(List<Transaction> transactions, String path) {
        strategy.save(transactions, path);
    }

    public List<Transaction> load(String path) {
        return strategy.load(path);
    }
}