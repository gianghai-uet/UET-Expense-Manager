/**
 * Địa chỉ của file code
 */
package com.expensemanager.controller;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Lớp quản lý các giao dịch, ví và danh mục chi tiêu (ExpenseManager).
 * Chịu trách nhiệm thực hiện các thao tác kiểm tra dữ liệu, thêm, xóa, sửa
 * và tìm kiếm giao dịch.
 */
public class ExpenseManager {
    private List<com.expensemanager.model.Transaction> transactions; // transactions: cac giao dich
    private List<String> wallets;
    private List<String> categories;

    /**
     * Hàm khởi tạo (Constructor).
     * Khởi tạo các danh sách trống cho giao dịch, ví và danh mục.
     */
    public ExpenseManager() {
        this.transactions = new ArrayList<>();
        this.wallets = new ArrayList<>();
        this.categories = new ArrayList<>();
    }

    /**
     * Hàm dùng để kiểm tra lỗi dữ liệu đầu vào.
     */
    public void validateData(double amount, String dateStr, double currentBalance) throws Exception {
        // Bắt buộc: Chặn đứng trường hợp số tiền âm
        if (amount < 0) {
            throw new IllegalArgumentException("Lỗi nhập liệu: Số tiền nhập vào không được âm!");
        }

        // Bắt buộc: Chặn đứng trường hợp ngày sai định dạng (Chuẩn là YYYY-MM-DD)
        try {
            LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Lỗi nhập liệu: Ngày tháng sai định dạng! Vui lòng nhập theo dạng YYYY-MM-DD.");
        }

        // Bắt buộc: Chặn đứng trường hợp chi vượt quá số dư trong ví
        if (amount > currentBalance) {
            throw new Exception("Lỗi hệ thống: Số tiền chi vượt quá số dư hiện có trong ví!");
        }
    }

    /**
     * Hàm Thêm Giao Dịch.
     */
    public void addTransaction(com.expensemanager.model.Transaction t, double amount, String dateStr, double currentBalance) throws Exception {
        // 1. Gọi hàm kiểm tra lỗi trước, nếu sai logic sẽ tự quăng Exception để dừng chương trình
        validateData(amount, dateStr, currentBalance);

        // 2. Nếu vượt qua lưới lọc ở trên, tiến hành thêm giao dịch vào danh sách
        transactions.add(t);
        System.out.println("Thêm giao dịch thành công!");
    }

    /**
     * Hàm Xóa Giao Dịch.
     */
    public boolean removeTransaction(com.expensemanager.model.Transaction t) {
        return transactions.remove(t);
    }

    /**
     * Hàm Sửa Giao Dịch.
     */
    public void updateTransaction(int index, com.expensemanager.model.Transaction newTransaction, double amount, String dateStr, double currentBalance) throws Exception {
        // 1. Kiểm tra xem vị trí (index) cần sửa có hợp lệ trong danh sách không
        if (index >= 0 && index < transactions.size()) {
            // 2. Kiểm tra dữ liệu mới nhập vào xem có bị lỗi tiền âm, ngày sai hay chi vượt số dư không
            validateData(amount, dateStr, currentBalance);

            // 3. Tiến hành thay thế giao dịch cũ bằng giao dịch mới tại vị trí index
            transactions.set(index, newTransaction);
            System.out.println("Cập nhật giao dịch thành công!");
        } else {
            // Nếu truyền vào vị trí lung tung
            throw new IndexOutOfBoundsException("Không tìm thấy vị trí giao dịch cần sửa!");
        }
    }

    /**
     * Hàm Tìm Kiếm Giao Dịch theo từ khóa nội dung.
     */
    public List<com.expensemanager.model.Transaction> searchTransaction(String keyword) {
        List<com.expensemanager.model.Transaction> result = new ArrayList<>();

        for (com.expensemanager.model.Transaction t : transactions) {
            if (t.toString().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(t);
            }
        }
        return result;
    }

    /**
     * Lấy danh sách giao dịch ra để hiển thị lên giao diện.
     */
    public List<com.expensemanager.model.Transaction> getTransactions() {
        return transactions;
    }
}
