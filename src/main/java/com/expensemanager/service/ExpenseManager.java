package com.expensemanager.service;

import com.expensemanager.enums.TransactionType;
import com.expensemanager.model.Budget;
import com.expensemanager.model.Category;
import com.expensemanager.model.SavingGoal;
import com.expensemanager.model.Transaction;
import com.expensemanager.model.Wallet;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExpenseManager {

    // Khởi tạo một thể hiện duy nhất của lớp quản lý theo mẫu Singleton.
    // Dùng volatile để đảm bảo đồng bộ hóa an toàn khi có nhiều luồng cùng truy cập.
    private static volatile ExpenseManager instance;

    // Khai báo các danh sách lưu trữ dữ liệu trung tâm của phần mềm.
    private List<Transaction> transactions;
    private List<Wallet> wallets;
    private List<Category> categories;
    private List<Budget> budgets;
    private List<SavingGoal> savingGoals;

    // Ngăn chặn việc tự ý khởi tạo đối tượng bằng cách khóa hàm dựng thành private.
    private ExpenseManager() {
        this.transactions = new ArrayList<>();
        this.wallets = new ArrayList<>();
        this.categories = new ArrayList<>();
        this.budgets = new ArrayList<>();
        this.savingGoals = new ArrayList<>();
    }

    // Cung cấp một cổng truy cập duy nhất để lấy bộ não trung tâm ra sử dụng.
    public static ExpenseManager getInstance() {
        if (instance == null) {
            synchronized (ExpenseManager.class) {
                if (instance == null) {
                    instance = new ExpenseManager();
                }
            }
        }
        return instance;
    }

    // Cập nhật toàn bộ danh sách giao dịch một cách an toàn.
    public void setTransactions(List<Transaction> transactions) {
        this.transactions = (transactions != null) ? transactions : new ArrayList<>();
    }

    // Lấy danh sách toàn bộ các giao dịch đang có trong hệ thống.
    public List<Transaction> getTransactions() {
        return transactions;
    }

    // Lấy danh sách toàn bộ các ví thanh toán.
    public List<Wallet> getWallets() {
        return wallets;
    }

    // Hàm dùng để kiểm tra tính hợp lệ của dữ liệu trước khi thêm mới.
    public void validateData(double amount, String dateString, double currentBalance, boolean isExpense) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền giao dịch phải lớn hơn 0!");
        }

        if (dateString == null || dateString.trim().isEmpty()) {
            throw new IllegalArgumentException("Ngày tháng không được để trống!");
        }

        try {
            LocalDate.parse(dateString);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Ngày tháng sai định dạng, vui lòng nhập theo chuẩn YYYY-MM-DD.");
        }

        if (isExpense && amount > currentBalance) {
            throw new IllegalArgumentException("Số tiền chi vượt quá số dư hiện có trong ví!");
        }
    }

    // Thêm một giao dịch mới vào hệ thống sau khi đã vượt qua các vòng kiểm tra.
    public boolean addTransaction(Transaction transaction, double currentBalance, boolean isExpense) {
        if (transaction == null) {
            return false;
        }

        // Gọi hàm xác thực dữ liệu trước khi thực sự thêm vào danh sách.
        validateData(transaction.getAmount(), transaction.getDate().toString(), currentBalance, isExpense);
        transactions.add(transaction);
        return true;
    }

    // Gỡ bỏ một giao dịch khỏi danh sách lưu trữ.
    public boolean removeTransaction(Transaction transaction) {
        return transactions.remove(transaction);
    }

    // ==========================================
    // --- PHẦN XỬ LÝ LOGIC THỐNG KÊ BIỂU ĐỒ ---
    // ==========================================

    // Thống kê tổng số tiền đã chi tiêu theo từng danh mục cụ thể.
    public Map<String, Double> getStatisticsByCategory() {
        Map<String, Double> result = new HashMap<>();

        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.EXPENSE) {
                String categoryName = transaction.getCategory();
                double currentAmount = result.getOrDefault(categoryName, 0.0);
                result.put(categoryName, currentAmount + transaction.getAmountInVND());
            }
        }
        return result;
    }

    // Thống kê tổng tiền thu hoặc chi được gom nhóm theo từng tháng.
    public Map<String, Double> getTotalByMonth(TransactionType type) {
        Map<String, Double> result = new HashMap<>();

        for (Transaction transaction : transactions) {
            if (transaction.getType() == type && transaction.getDate() != null) {
                String monthKey = String.format("%d-%02d", transaction.getDate().getYear(), transaction.getDate().getMonthValue());
                double currentTotal = result.getOrDefault(monthKey, 0.0);
                result.put(monthKey, currentTotal + transaction.getAmountInVND());
            }
        }
        return result;
    }

    // Tìm kiếm khoản chi tiêu có số tiền nhỏ nhất để hiển thị lên bảng điều khiển.
    public Transaction getMinExpense() {
        Transaction minExpense = null;

        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.EXPENSE) {
                if (minExpense == null || transaction.getAmountInVND() < minExpense.getAmountInVND()) {
                    minExpense = transaction;
                }
            }
        }
        return minExpense;
    }

    // Xếp hạng các danh mục tốn kém nhất theo thứ tự giảm dần.
    public List<Map.Entry<String, Double>> getTopExpensiveCategories() {
        Map<String, Double> statistics = getStatisticsByCategory();
        List<Map.Entry<String, Double>> sortedList = new ArrayList<>(statistics.entrySet());

        // Sắp xếp danh sách dựa trên giá trị số tiền từ lớn đến bé.
        sortedList.sort((entry1, entry2) -> Double.compare(entry2.getValue(), entry1.getValue()));
        return sortedList;
    }

    // ==========================================
    // --- BỔ SUNG LOGIC CHO ISSUE 5: NGÂN SÁCH ---
    // ==========================================

    // Lấy danh sách các hạn mức ngân sách đã được thiết lập.
    public List<Budget> getBudgets() {
        return budgets;
    }

    // Thêm một ngân sách mới và chặn việc tạo trùng lặp cho cùng một danh mục.
    public void addBudget(Budget budget) {
        if (budget.getLimit() <= 0) {
            throw new IllegalArgumentException("Hạn mức ngân sách phải lớn hơn 0!");
        }

        // Quét danh sách để đảm bảo mỗi danh mục chỉ có duy nhất một hạn mức.
        for (Budget existingBudget : budgets) {
            if (existingBudget.getCategory().equals(budget.getCategory())) {
                throw new IllegalStateException("Danh mục này đã được thiết lập ngân sách, vui lòng sửa hoặc xóa cái cũ.");
            }
        }

        budgets.add(budget);
    }

    // Tính tổng số tiền đã thực chi cho một danh mục bất kỳ.
    public double getSpentAmountByCategory(String categoryName) {
        double totalSpent = 0;

        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.EXPENSE && transaction.getCategory().equals(categoryName)) {
                totalSpent += transaction.getAmount();
            }
        }
        return totalSpent;
    }

    // ==========================================
    // --- BỔ SUNG LOGIC QUẢN LÝ VÍ (WALLET)  ---
    // ==========================================

    // Thêm ví mới vào hệ thống và chặn tạo ví trùng tên.
    public void addWallet(Wallet wallet) {
        for (Wallet existingWallet : wallets) {
            if (existingWallet.getName().equalsIgnoreCase(wallet.getName())) {
                throw new IllegalArgumentException("Tên ví này đã tồn tại, vui lòng chọn tên khác.");
            }
        }
        wallets.add(wallet);
    }

    // ==========================================
    // --- BỔ SUNG LOGIC QUẢN LÝ DANH MỤC     ---
    // ==========================================

    // Lấy danh sách phân loại thu chi, tự động mồi dữ liệu nếu danh sách đang rỗng.
    public List<Category> getCategories() {
        if (categories.isEmpty()) {
            categories.add(new Category("Lương", TransactionType.INCOME));
            categories.add(new Category("Quà tặng", TransactionType.INCOME));
            categories.add(new Category("Ăn uống", TransactionType.EXPENSE));
            categories.add(new Category("Đi lại", TransactionType.EXPENSE));
            categories.add(new Category("Giải trí", TransactionType.EXPENSE));
        }
        return categories;
    }

    // Thêm danh mục mới do người dùng tự tạo.
    public void addCategory(Category category) {
        for (Category existingCategory : categories) {
            if (existingCategory.getName().equalsIgnoreCase(category.getName()) && existingCategory.getType() == category.getType()) {
                throw new IllegalArgumentException("Danh mục này đã tồn tại trong hệ thống!");
            }
        }
        categories.add(category);
    }

    // ==========================================================
    // --- BỔ SUNG LOGIC CHO ISSUE 13: MỤC TIÊU TIẾT KIỆM     ---
    // ==========================================================

    // Lấy danh sách các mục tiêu tiết kiệm đang được theo dõi.
    public List<SavingGoal> getSavingGoals() {
        return savingGoals;
    }

    // Thêm một mục tiêu tiết kiệm mới vào hệ thống.
    public void addSavingGoal(SavingGoal goal) {
        if (goal.getTargetAmount() <= 0) {
            throw new IllegalArgumentException("Số tiền mục tiêu phải lớn hơn 0!");
        }

        for (SavingGoal existingGoal : savingGoals) {
            if (existingGoal.getName().equalsIgnoreCase(goal.getName())) {
                throw new IllegalArgumentException("Mục tiêu tiết kiệm này đã tồn tại, vui lòng chọn tên khác.");
            }
        }

        savingGoals.add(goal);
    }

    // Xử lý nghiệp vụ trích tiền từ ví thực tế đưa vào quỹ mục tiêu tiết kiệm.
    public void transferToSavingGoal(String goalName, String walletName, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Số tiền trích vào mục tiêu phải lớn hơn 0!");
        }

        // Tìm kiếm ví nguồn dựa trên tên được truyền vào.
        Wallet sourceWallet = wallets.stream()
                .filter(wallet -> wallet.getName().equals(walletName))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy ví thanh toán hợp lệ."));

        // Tìm kiếm mục tiêu tiết kiệm tương ứng để nhận tiền.
        SavingGoal targetGoal = savingGoals.stream()
                .filter(goal -> goal.getName().equals(goalName))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy mục tiêu tiết kiệm tương ứng."));

        // Lệnh rút tiền sẽ tự động bắt lỗi và dừng quá trình nếu số dư trong ví không đủ.
        sourceWallet.withdraw(amount);
        targetGoal.addAmount(amount);
    }
}