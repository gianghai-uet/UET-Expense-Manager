package com.expensemanager.model;

public class Budget {
    private String category;
    private double limit;
    private String period;

    public Budget(String category, double limit, String period) {
        this.category = category;
        this.limit = limit;
        this.period = period;
    }

    // Hàm kiểm tra xem số tiền chi tiêu đã vượt quá hạn mức ngân sách hay chưa.
    public boolean isExceeded(double spent) {
        return spent > limit;
    }

    // Lấy tên danh mục của ngân sách.
    public String getCategory() {
        return category;
    }

    // Cập nhật tên danh mục cho ngân sách.
    public void setCategory(String category) {
        this.category = category;
    }

    // Lấy số tiền giới hạn tối đa được phép chi.
    public double getLimit() {
        return limit;
    }

    // Thiết lập số tiền giới hạn mới cho ngân sách.
    public void setLimit(double limit) {
        // Ngăn chặn việc hệ thống ghi nhận hạn mức ngân sách là số âm.
        if (limit < 0) {
            throw new IllegalArgumentException("Hạn mức ngân sách không được phép âm.");
        }
        this.limit = limit;
    }

    // Lấy chu kỳ lặp lại của ngân sách (Ví dụ: Tháng, Tuần).
    public String getPeriod() {
        return period;
    }

    // Thay đổi chu kỳ hoạt động của ngân sách.
    public void setPeriod(String period) {
        this.period = period;
    }
}