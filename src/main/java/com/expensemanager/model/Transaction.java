package com.expensemanager.model;

import com.expensemanager.enums.TransactionType;
import java.time.LocalDate;

public abstract class Transaction {
    // Đã chuyển toàn bộ từ protected sang private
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
        this.id = id;
        this.amount = amount;
        this.currency = (currency != null) ? currency.toUpperCase() : "VND";
        this.date = date;
        this.note = note;
        this.category = category;
        this.wallet = wallet;

        // Đã XÓA lệnh gọi API ExchangeRateService ở đây để tôn trọng mô hình MVC[cite: 3].
        // Việc gọi mạng sẽ được chuyển ra ngoài (Controller/Service).
        this.amountInVND = amount;
    }

    // --- Getters & Setters ---
    public String getId() { return id; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getNote() { return note; }
    public String getCategory() { return category; }
    public String getWallet() { return wallet; }
    public String getCurrency() { return currency; }
    public double getAmountInVND() { return amountInVND; }

    public void setAmountInVND(double amountInVND) {
        this.amountInVND = amountInVND;
    }

    public abstract TransactionType getType();
    public abstract double getSignedAmount();

    @Override
    public String toString() {
        return String.format("[%s] ID: %s | Số tiền: %,.0f %s | Ngày: %s | Danh mục: %s | Ví: %s | Ghi chú: %s",
                getType(), id, amount, currency, date, category, wallet, note);
    }
}