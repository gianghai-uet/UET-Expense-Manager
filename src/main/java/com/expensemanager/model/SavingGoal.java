package com.expensemanager.model;

import java.time.LocalDate;

public class SavingGoal {
    private String id;
    private String name;          // tên mục tiêu,
    private double targetAmount;  // số tiền cần đạt
    private double currentAmount; // số tiền hiện có
    private LocalDate deadline;   // ngày hết hạn

    public SavingGoal(String id, String name, double targetAmount, LocalDate deadline) {
        // constructor khởi tạo
        this.id = id;
        this.name = name;
        this.targetAmount = targetAmount;
        this.currentAmount = 0;
        this.deadline = deadline;
    }

    // Cộng thêm tiền khi người dùng trích từ ví vào mục tiêu
    public void addAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền phải lớn hơn 0");
        }
        this.currentAmount += amount;
        if (this.currentAmount > this.targetAmount) {
            this.currentAmount = this.targetAmount; // không vượt quá mục tiêu
        }
    }

    // Tính phần trăm hoàn thành
    public double getProgressPercentage() {
        if (targetAmount <= 0) return 0;
        return Math.min(100.0, (currentAmount / targetAmount) * 100);
    }

    public boolean isCompleted() {
        return currentAmount >= targetAmount;
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(deadline) && !isCompleted();
    }

    // Getter/Setter
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getTargetAmount() { return targetAmount; }
    public void setTargetAmount(double targetAmount) { this.targetAmount = targetAmount; }

    public double getCurrentAmount() { return currentAmount; }
    public void setCurrentAmount(double currentAmount) { this.currentAmount = currentAmount; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    @Override
    public String toString() {
        return String.format("%s: %.0f/%.0f (%.1f%%)", name, currentAmount, targetAmount, getProgressPercentage());
    }

}