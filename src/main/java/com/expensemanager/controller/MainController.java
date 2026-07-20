/**
 * Địa chỉ của file code, báo cho máy tính biết file ExpenseManager
 * đang nằm trong thư mục Package tên là controller.
 */
package com.expensemanager.controller;

import java.util.ArrayList; // ArrayList là DANH SÁCH THẬT bằng xương bằng thịt để cấp phát vùng nhớ
import java.util.List;      // List là một KIỂU DANH SÁCH (khung mô tả mảng co giãn)
import java.time.LocalDate; // Chỉ cho máy biết class LocalDate nằm ở đâu để dùng
import java.time.format.DateTimeParseException; // Chỉ cho máy biết class bắt lỗi ngày nằm ở đâu

/**
 * Lớp quản lý các giao dịch, ví và danh mục chi tiêu (ExpenseManager).
 * Chịu trách nhiệm thực hiện các thao tác kiểm tra dữ liệu, thêm, xóa, sửa
 * và tìm kiếm giao dịch.
 *
 * @author Tran Quoc Tuan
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
     *
     * @param amount         Số tiền của giao dịch
     * @param dateStr        Chuỗi ngày tháng cần kiểm tra
     * @param currentBalance Số dư hiện tại có trong ví
     * @throws IllegalArgumentException Nếu số tiền âm hoặc ngày sai định dạng
     * @throws Exception                Nếu số tiền chi vượt quá số dư hiện có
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
     *
     * @param t              Đối tượng giao dịch cần thêm
     * @param amount         Số tiền của giao dịch
     * @param dateStr        Chuỗi ngày tháng của giao dịch
     * @param currentBalance Số dư hiện tại trong ví
     * @throws Exception Nếu dữ liệu đầu vào không hợp lệ hoặc vượt quá số dư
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
     *
     * @param t Đối tượng giao dịch cần xóa
     * @return true nếu xóa thành công, false nếu không tìm thấy giao dịch để xóa
     */
    public boolean removeTransaction(com.expensemanager.model.Transaction t) {
        return transactions.remove(t);
    }

    /**
     * Hàm Sửa Giao Dịch.
     *
     * @param index          Vị trí của giao dịch cần sửa trong danh sách
     * @param newTransaction Đối tượng giao dịch mới sẽ thay thế
     * @param amount         Số tiền mới
     * @param dateStr        Chuỗi ngày tháng mới
     * @param currentBalance Số dư hiện tại của ví
     * @throws IndexOutOfBoundsException Nếu vị trí index truyền vào nằm ngoài phạm vi danh sách
     * @throws Exception                 Nếu dữ liệu sửa đổi không hợp lệ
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
            // Nếu truyền vào vị trí linh tinh (ví dụ danh sách có 5 phần tử mà đòi sửa phần tử thứ 10)
            throw new IndexOutOfBoundsException("Không tìm thấy vị trí giao dịch cần sửa!");
        }
    }

    /**
     * Hàm Tìm Kiếm Giao Dịch theo từ khóa nội dung.
     *
     * @param keyword Từ khóa tìm kiếm (không phân biệt chữ hoa, chữ thường)
     * @return Danh sách các giao dịch có nội dung chứa từ khóa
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
     *
     * @return Danh sách toàn bộ giao dịch hiện tại
     */
    public List<com.expensemanager.model.Transaction> getTransactions() {
        return transactions;
    }
}
