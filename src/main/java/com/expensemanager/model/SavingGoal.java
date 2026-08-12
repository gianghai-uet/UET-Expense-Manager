package com.expensemanager.model;

import java.time.LocalDate;

public class SavingGoal {
    private String id;
    private String name;
    private double targetAmount;
    private double currentAmount;
    private LocalDate deadline;

    public SavingGoal(String id, String name, double targetAmount, LocalDate deadline) {
        // Kiểm tra tính hợp lệ của các tham số đầu vào để bảo vệ dữ liệu.
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên mục tiêu không được để trống.");
        }
        if (targetAmount <= 0) {
            throw new IllegalArgumentException("Số tiền mục tiêu phải lớn hơn 0.");
        }
        if (deadline == null) {
            throw new IllegalArgumentException("Ngày hết hạn không được để trống.");
        }

        this.id = id;
        this.name = name.trim();
        this.targetAmount = targetAmount;
        this.currentAmount = 0;
        this.deadline = deadline;
    }

    // Cộng thêm tiền khi người dùng trích từ ví vào mục tiêu tiết kiệm.
    public void addAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền nạp vào mục tiêu phải lớn hơn 0.");
        }
        this.currentAmount += amount;

        // Đảm bảo số tiền hiện có không bao giờ vượt quá mức mục tiêu đề ra ban đầu.
        if (this.currentAmount > this.targetAmount) {
            this.currentAmount = this.targetAmount;
        }
    }

    // Tính toán tỷ lệ phần trăm hoàn thành của mục tiêu.
    public double getProgressPercentage() {
        if (targetAmount <= 0) {
            return 0;
        }
        return Math.min(100.0, (currentAmount / targetAmount) * 100);
    }

    // Kiểm tra xem mục tiêu đã gom đủ số tiền hay chưa.
    public boolean isCompleted() {
        return currentAmount >= targetAmount;
    }

    // Kiểm tra xem mục tiêu đã quá thời hạn mà vẫn chưa hoàn thành hay không.
    public boolean isExpired() {
        return LocalDate.now().isAfter(deadline) && !isCompleted();
    }

    // Lấy mã định danh hệ thống của mục tiêu.
    public String getId() { return id; }

    // Cập nhật mã định danh hệ thống.
    public void setId(String id) { this.id = id; }

    // Lấy tên hiển thị của mục tiêu tiết kiệm.
    public String getName() { return name; }

    // Cập nhật tên của mục tiêu tiết kiệm một cách an toàn.
    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name.trim();
        }
    }

    // Lấy số tiền mục tiêu cần phải đạt được.
    public double getTargetAmount() { return targetAmount; }

    // Cập nhật mức tiền mục tiêu mới.
    public void setTargetAmount(double targetAmount) {
        if (targetAmount > 0) {
            this.targetAmount = targetAmount;
        }
    }

    // Lấy số tiền hiện tại đang có trong quỹ tiết kiệm này.
    public double getCurrentAmount() { return currentAmount; }

    // Cập nhật trực tiếp số tiền hiện tại.
    public void setCurrentAmount(double currentAmount) {
        if (currentAmount >= 0) {
            this.currentAmount = currentAmount;
        }
    }

    // Lấy thời hạn dự kiến hoàn thành mục tiêu.
    public LocalDate getDeadline() { return deadline; }

    // Cập nhật thời hạn mới cho mục tiêu.
    public void setDeadline(LocalDate deadline) {
        if (deadline != null) {
            this.deadline = deadline;
        }
    }

    // Hiển thị chuỗi tóm tắt tình trạng của mục tiêu tiết kiệm.
    @Override
    public String toString() {
        return String.format("%s: %.0f/%.0f (%.1f%%)", name, currentAmount, targetAmount, getProgressPercentage());
    }
}