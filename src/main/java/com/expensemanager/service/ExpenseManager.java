package com.expensemanager.service;

import com.expensemanager.enums.TransactionType;
import com.expensemanager.model.Transaction;
import com.expensemanager.model.Wallet;

import java.util.HashMap;
import java.util.Map;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class ExpenseManager {
    // Cài đặt Singleton Pattern
    private static ExpenseManager instance;

    private List<Transaction> transactions;
    private List<Wallet> wallets;
    private List<String> categories;

    // Khóa Constructor lại
    private ExpenseManager() {
        this.transactions = new ArrayList<>();
        this.wallets = new ArrayList<>();
        this.categories = new ArrayList<>();
    }

    public static ExpenseManager getInstance() {
        if (instance == null) {
            instance = new ExpenseManager();
        }
        return instance;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = (transactions != null) ? transactions : new ArrayList<>();
    }

    public List<Transaction> getTransactions() { return transactions; }
    public List<Wallet> getWallets() { return wallets; }
    public List<String> getCategories() { return categories; }

    public void validateData(double amount, String dateStr, double currentBalance, boolean isExpense) throws Exception {
        if (amount <= 0) throw new IllegalArgumentException("Số tiền giao dịch phải lớn hơn 0!");
        if (dateStr == null || dateStr.trim().isEmpty()) throw new IllegalArgumentException("Ngày tháng không được để trống!");
        try {
            LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Ngày tháng sai định dạng! Vui lòng nhập YYYY-MM-DD.");
        }
        if (isExpense && amount > currentBalance) {
            throw new Exception("Số tiền chi vượt quá số dư hiện có trong ví!");
        }
    }

    public boolean addTransaction(Transaction t, double currentBalance, boolean isExpense) throws Exception {
        if (t == null) return false;
        validateData(t.getAmount(), t.getDate().toString(), currentBalance, isExpense);

        // TÍCH HỢP ISSUE 11: Gọi API Tỷ giá ở đây thay vì ở Model
        // double convertedVND = ExchangeRateService.convertToVND(t.getAmount(), t.getCurrency());
        // t.setAmountInVND(convertedVND);

        transactions.add(t);
        return true;
    }

    public boolean removeTransaction(Transaction t) {
        return transactions.remove(t);
    }

    // --- LOGIC THỐNG KÊ ---
    public Map<String, Double> getStatisticsByCategory() {
        Map<String, Double> res = new HashMap<>();
        for (Transaction t : transactions) {
            if (t.getType() == TransactionType.EXPENSE) {
                String cate = t.getCategory();
                res.put(cate, res.getOrDefault(cate, 0.0) + t.getAmountInVND());
            }
        }
        return res;
    }

    public Map<String, Double> getTotalByMonth(TransactionType type) {
        Map<String, Double> res = new HashMap<>();
        for (Transaction t : transactions) {
            if (t.getType() == type && t.getDate() != null) {
                String monthKey = String.format("%d-%02d", t.getDate().getYear(), t.getDate().getMonthValue());
                res.put(monthKey, res.getOrDefault(monthKey, 0.0) + t.getAmountInVND());
            }
        }
        return res;
    }

    public Transaction getMinExpense() {
        Transaction min = null;
        for (Transaction t : transactions) {
            if (t.getType() == TransactionType.EXPENSE) {
                if (min == null || t.getAmountInVND() < min.getAmountInVND()) {
                    min = t;
                }
            }
        }
        return min;
    }

    public List<Map.Entry<String, Double>> getTopExpensiveCategories() {
        Map<String, Double> stats = getStatisticsByCategory();
        List<Map.Entry<String, Double>> sortedList = new ArrayList<>(stats.entrySet());
        sortedList.sort((o1, o2) -> Double.compare(o2.getValue(), o1.getValue()));
        return sortedList;
    }
    // ==========================================
    // --- BỔ SUNG LOGIC CHO ISSUE 5: NGÂN SÁCH ---
    // ==========================================
    private List<com.expensemanager.model.Budget> budgets = new ArrayList<>();

    public List<com.expensemanager.model.Budget> getBudgets() {
        return budgets;
    }

    public void addBudget(com.expensemanager.model.Budget budget) throws Exception {
        // Kiểm tra xem danh mục này đã có ngân sách chưa (Mỗi danh mục chỉ có 1 hạn mức)
        for (com.expensemanager.model.Budget b : budgets) {
            if (b.getCategory().equals(budget.getCategory())) {
                throw new Exception("Danh mục này đã được thiết lập ngân sách! Vui lòng xóa hoặc sửa cái cũ.");
            }
        }
        if (budget.getLimit() <= 0) {
            throw new Exception("Hạn mức ngân sách phải lớn hơn 0!");
        }
        budgets.add(budget);
    }

    // Hàm tiện ích: Tính tổng số tiền ĐÃ CHI cho một danh mục cụ thể
    public double getSpentAmountByCategory(String category) {
        double totalSpent = 0;
        for (Transaction t : transactions) {
            if (t.getType() == TransactionType.EXPENSE && t.getCategory().equals(category)) {
                totalSpent += t.getAmount();
            }
        }
        return totalSpent;
    }
    // ==========================================
    // --- BỔ SUNG LOGIC QUẢN LÝ VÍ (WALLET)  ---
    // ==========================================
    public void addWallet(Wallet wallet) throws Exception {
        // Kiểm tra xem tên ví đã tồn tại chưa để tránh trùng lặp
        for (Wallet w : wallets) {
            if (w.getName().equalsIgnoreCase(wallet.getName())) {
                throw new Exception("Tên ví này đã tồn tại! Vui lòng chọn tên khác.");
            }
        }
        wallets.add(wallet);
    }
}