package com.expensemanager.controller;

import com.expensemanager.model.Transaction;
import com.expensemanager.model.Wallet;
import com.expensemanager.storage.CsvStorage;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Class ExpenseManager - Điều khiển logic ứng dụng.
 */
public class ExpenseManager {
    private List<Transaction> transactions;
    private List<Wallet> wallets;
    private List<String> categories;
    private CsvStorage storage; // Khai báo storage để lưu dữ liệu lâu dài

    public ExpenseManager() {
        this.transactions = new ArrayList<>();
        this.wallets = new ArrayList<>();
        this.categories = new ArrayList<>();
        this.storage = new CsvStorage(); // Khởi tạo Storage

        // Load dữ liệu cũ từ file lên RAM khi khởi động
        // this.transactions = storage.loadTransactions();
    }

    public void validateData(double amount, String dateStr, double currentBalance, boolean isExpense) throws Exception {
        // Chặn số tiền âm
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền giao dịch phải lớn hơn 0!");
        }

        // Chặn ngày sai định dạng
        if (dateStr == null || dateStr.trim().isEmpty()) {
            throw new IllegalArgumentException("Ngày tháng không được để trống!");
        }
        try {
            LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Ngày tháng sai định dạng! Vui lòng nhập YYYY-MM-DD.");
        }

        // CHỈ CHẶN VƯỢT SỐ DƯ KHI LÀ GIAO DỊCH CHI TIÊU (isExpense = true)
        if (isExpense && amount > currentBalance) {
            throw new Exception("Số tiền chi vượt quá số dư hiện có trong ví!");
        }
    }

    public boolean addTransaction(Transaction t, double currentBalance, boolean isExpense) throws Exception {
        if (t == null) return false;

        validateData(t.getAmount(), t.getDate(), currentBalance, isExpense);

        // Thêm vào danh sách trên RAM
        transactions.add(t);

        return true; // Trả về true để UI biết mà mở Popup báo Thành công
    }

    public boolean removeTransaction(Transaction t) {
        boolean removed = transactions.remove(t);
        if (removed) {
        }
        return removed;
    }

    public boolean updateTransaction(int index, Transaction newTransaction, double currentBalance, boolean isExpense) throws Exception {
        if (index < 0 || index >= transactions.size()) {
            throw new IndexOutOfBoundsException("Không tìm thấy vị trí giao dịch cần sửa!");
        }

        validateData(newTransaction.getAmount(), newTransaction.getDate(), currentBalance, isExpense);

        transactions.set(index, newTransaction);
        return true;
    }

    public List<Transaction> searchTransaction(String keyword) {
        List<Transaction> result = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return result;
        }

        String lowerKey = keyword.toLowerCase();
        for (Transaction t : transactions) {
            if (t != null && t.toString() != null && t.toString().toLowerCase().contains(lowerKey)) {
                result.add(t);
            }
        }
        return result;
    }

    public boolean addWallet(Wallet wallet) {
        if (wallet != null && !wallets.contains(wallet)) {
            wallets.add(wallet);
            // storage.saveWallets(wallets);
            return true;
        }
        return false;
    }

    public boolean addCategory(String category) {
        if (category != null && !category.trim().isEmpty() && !categories.contains(category)) {
            categories.add(category);
            return true;
        }
        return false;
    }

    public List<Transaction> getTransactions() { return transactions; }
    public List<Wallet> getWallets() { return wallets; }
    public List<String> getCategories() { return categories; }
}
