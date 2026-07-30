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

    // Hàm kiểm tra xem số tiền chi tiêu đã vượt ngân sách chưa
    public boolean isExceeded(double spent) {
        return spent > limit;
    }

    // Các hàm Getter và Setter
    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getLimit() {
        return limit;
    }

    public void setLimit(double limit) {
        this.limit = limit;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }
}
