package com.expensemanager.model;

public class User {
    // Khai báo các thuộc tính của người dùng với phạm vi private để đảm bảo tính đóng gói.
    private String username;
    private String passwordHash;
    private String salt;

    public User(String username, String passwordHash, String salt) {
        // Kiểm tra dữ liệu đầu vào để đảm bảo không có trường nào bị bỏ trống.
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên đăng nhập không được để trống.");
        }
        if (passwordHash == null || passwordHash.trim().isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu băm không được để trống.");
        }
        if (salt == null || salt.trim().isEmpty()) {
            throw new IllegalArgumentException("Chuỗi mã hóa salt không được để trống.");
        }

        this.username = username.trim();
        this.passwordHash = passwordHash;
        this.salt = salt;
    }

    // Lấy tên đăng nhập của người dùng.
    public String getUsername() {
        return this.username;
    }

    // Cập nhật tên đăng nhập mới một cách an toàn.
    public void setUsername(String username) {
        if (username != null && !username.trim().isEmpty()) {
            this.username = username.trim();
        }
    }

    // Lấy chuỗi mật khẩu đã được băm.
    public String getPasswordHash() {
        return passwordHash;
    }

    // Cập nhật lại chuỗi mật khẩu băm.
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    // Lấy chuỗi muối (salt) dùng để giải mã hoặc băm mật khẩu.
    public String getSalt() {
        return salt;
    }

    // Cập nhật lại chuỗi muối mới.
    public void setSalt(String salt) {
        this.salt = salt;
    }
}
