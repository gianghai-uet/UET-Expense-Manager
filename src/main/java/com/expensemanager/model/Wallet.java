package com.expensemanager.model;

/**
 * Lớp trừu tượng định nghĩa cấu trúc chung cho các loại Ví hoặc Tài khoản.
 */
public abstract class Wallet {

    // Đảm bảo tính đóng gói bằng từ khóa private để ngăn việc sửa đổi trực tiếp từ bên ngoài.
    private String name;
    private double balance;

    public Wallet(String name, double balance) {
        // Kiểm tra để không cho phép tạo ví không có tên.
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên ví không được để trống.");
        }
        this.name = name.trim();
        this.balance = balance;
    }

    // Lấy tên của ví hiện tại.
    public String getName() {
        return name;
    }

    // Lấy số dư khả dụng trong ví.
    public double getBalance() {
        return balance;
    }

    // Cập nhật lại số dư, chỉ cho phép các lớp con truy cập thông qua từ khóa protected.
    protected void setBalance(double balance) {
        this.balance = balance;
    }

    // Hàm trừu tượng bắt buộc các lớp con phải tự định nghĩa logic nạp tiền.
    public abstract void deposit(double amount);

    // Hàm trừu tượng bắt buộc các lớp con phải tự định nghĩa logic rút tiền và ném ra lỗi nếu cần.
    public abstract void withdraw(double amount) throws IllegalArgumentException;

    // Hiển thị tóm tắt thông tin của ví dưới dạng chuỗi văn bản dễ nhìn.
    @Override
    public String toString() {
        return String.format("Ví: %s | Số dư: %,.0f VND", name, balance);
    }
}