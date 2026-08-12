package com.expensemanager.model;

import com.expensemanager.enums.TransactionType;
import java.time.LocalDate;

public abstract class Transaction {
    private String id;
    private double amount;
    private LocalDate date;
    private String note;
    private String category;
    private String wallet;
    private String currency;
    private double amountInVND;

    public Transaction(String id, double amount, LocalDate date, String note, String category, String wallet) {
        this(id, amount, "VND", date, note, category, wallet);
    }

    public Transaction(String id, double amount, String currency, LocalDate date, String note, String category, String wallet) {
        // Kiểm tra và bảo vệ dữ liệu đầu vào không bị rỗng hoặc sai định dạng cơ bản.
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã giao dịch không được để trống.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Danh mục giao dịch không được để trống.");
        }
        if (wallet == null || wallet.trim().isEmpty()) {
            throw new IllegalArgumentException("Nguồn tiền (ví) không được để trống.");
        }

        this.id = id.trim();
        this.amount = amount;
        this.currency = (currency != null && !currency.trim().isEmpty()) ? currency.trim().toUpperCase() : "VND";
        this.date = (date != null) ? date : LocalDate.now();
        this.note = (note != null) ? note.trim() : "";
        this.category = category.trim();
        this.wallet = wallet.trim();

        // Tách logic gọi API tỷ giá ra khỏi Model để tuân thủ chặt chẽ mô hình MVC.
        this.amountInVND = amount;
    }

    // Lấy mã định danh duy nhất của giao dịch.
    public String getId() { return id; }

    // Lấy số tiền gốc của giao dịch.
    public double getAmount() { return amount; }

    // Lấy ngày thực hiện giao dịch.
    public LocalDate getDate() { return date; }

    // Lấy thông tin ghi chú chi tiết.
    public String getNote() { return note; }

    // Lấy tên danh mục phân loại của giao dịch.
    public String getCategory() { return category; }

    // Lấy tên ví nguồn thực hiện giao dịch.
    public String getWallet() { return wallet; }

    // Lấy loại tiền tệ được sử dụng trong giao dịch.
    public String getCurrency() { return currency; }

    // Lấy số tiền đã được quy đổi sang tiền Việt Nam Đồng.
    public double getAmountInVND() { return amountInVND; }

    // Cập nhật lại số tiền sau khi đã quy đổi tỷ giá từ Service bên ngoài truyền vào.
    public void setAmountInVND(double amountInVND) {
        this.amountInVND = amountInVND;
    }

    // Hàm trừu tượng bắt buộc các lớp con phải tự định nghĩa loại giao dịch của mình.
    public abstract TransactionType getType();

    // Hàm trừu tượng bắt buộc các lớp con phải tự quyết định số tiền mang dấu âm hay dương.
    public abstract double getSignedAmount();

    // Hiển thị tóm tắt thông tin giao dịch thành một chuỗi văn bản.
    @Override
    public String toString() {
        return String.format("[%s] ID: %s | Số tiền: %,.0f %s | Ngày: %s | Danh mục: %s | Ví: %s | Ghi chú: %s",
                getType(), id, amount, currency, date, category, wallet, note);
    }
}