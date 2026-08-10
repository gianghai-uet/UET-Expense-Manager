package com.expensemanager.service;

import com.expensemanager.enums.TransactionType;
import com.expensemanager.model.Expense;
import com.expensemanager.model.Income;
import com.expensemanager.model.Transaction;

import java.time.LocalDate;

/**
 * FACTORY METHOD PATTERN:
 * Lý do áp dụng: Transaction là lớp trừu tượng, không thể khởi tạo trực tiếp.
 * Việc tạo Income hay Expense phụ thuộc vào TransactionType được người dùng chọn
 * (ví dụ trên giao diện Combobox INCOME/EXPENSE). Nếu để logic "if-else tạo đối tượng"
 * nằm rải rác ở nhiều Controller khác nhau, code sẽ trùng lặp và khó bảo trì.
 * => Factory Method gom toàn bộ logic khởi tạo Transaction vào MỘT nơi duy nhất,
 *    Controller chỉ cần gọi TransactionFactory.create(...) mà không cần biết chi tiết
 *    class con nào được tạo ra bên trong.
 *
 * Lưu ý: Class này CHỈ GỌI LẠI các constructor có sẵn của Income/Expense,
 * không thay đổi logic gốc của 2 class đó -> không ảnh hưởng tính năng đang chạy.
 */
public class TransactionFactory {

    // Overload 1: mặc định currency = VND (giữ đúng hành vi constructor gốc của Transaction)
    public static Transaction create(TransactionType type, String id, double amount, LocalDate date,
                                     String note, String category, String wallet,
                                     String extraField) {
        return switch (type) {
            case INCOME -> new Income(id, amount, date, note, category, wallet, extraField);
            case EXPENSE -> new Expense(id, amount, date, note, category, wallet, extraField);
        };
    }

    // Overload 2: có currency tùy chỉnh (khớp constructor thứ 2 của Transaction/Income/Expense)
    public static Transaction create(TransactionType type, String id, double amount, String currency,
                                     LocalDate date, String note, String category, String wallet,
                                     String extraField) {
        return switch (type) {
            case INCOME -> new Income(id, amount, currency, date, note, category, wallet, extraField);
            case EXPENSE -> new Expense(id, amount, currency, date, note, category, wallet, extraField);
        };
    }
}