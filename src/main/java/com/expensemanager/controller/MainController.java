package com.expensemanager.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.control.ProgressIndicator;
import javafx.concurrent.Task;

import com.expensemanager.model.Transaction;
import com.expensemanager.model.RecurringExpense;
import com.expensemanager.storage.SecureCsvStorage;
import com.expensemanager.storage.Storage;
import com.expensemanager.service.ExpenseManager;
import com.expensemanager.service.BillReminderService;

/**
 * Lớp điều khiển chính, chịu trách nhiệm chuyển đổi qua lại giữa các màn hình.
 */
public class MainController {

    @FXML private Button btnDashboard;
    @FXML private Button btnTransaction;
    @FXML private Button btnWallet;
    @FXML private Button btnBudget;
    @FXML private Button btnCategory;
    @FXML private Button btnSavingGoal;
    
    @FXML private StackPane contentArea;
    @FXML private ProgressIndicator loadingSpinner;

    private String currentUser;
    private String currentPassword;
    private Storage secureStorage;
    private BillReminderService billReminderService = new BillReminderService();

    /**
     * Hàm initialize() sẽ tự động chạy ngay sau khi file FXML được nạp xong.
     */
    @FXML
    public void initialize() {
        // --- GẮN SỰ KIỆN CHO CÁC NÚT BẤM MENU ---
        btnDashboard.setOnAction(event -> loadView("/fxml/DashboardView.fxml"));
        btnTransaction.setOnAction(event -> loadView("/fxml/TransactionView.fxml"));
        btnBudget.setOnAction(event -> loadView("/fxml/BudgetView.fxml"));
        btnWallet.setOnAction(event -> loadView("/fxml/WalletView.fxml"));
        btnCategory.setOnAction(event -> loadView("/fxml/CategoryView.fxml"));
        btnSavingGoal.setOnAction(event -> loadView("/fxml/SavingGoalView.fxml"));
    }

    /**
     * Hàm này được LoginController gọi tự động truyền dữ liệu sang
     */
    public void setCurrentUser(String username, String password) {
        this.currentUser = username;
        this.currentPassword = password;

        System.out.println("Đang nạp dữ liệu bảo mật cho user: " + username);

        // --- BẮT ĐẦU LUỒNG NGẦM ĐỌC DỮ LIỆU ĐA NGƯỜI DÙNG ---
        loadingSpinner.setVisible(true);

        Task<List<Transaction>> loadDataTask = new Task<>() {
            @Override
            protected List<Transaction> call() throws Exception {
                String filePath = "data/" + username + "_transactions.csv";
                // Áp dụng Strategy Pattern cho luồng tải dữ liệu bảo mật
                com.expensemanager.storage.StorageContext context = new com.expensemanager.storage.StorageContext(new SecureCsvStorage(password));
                Thread.sleep(1500); // Mô phỏng tải dữ liệu
                return context.load(filePath);
            }
        };

        loadDataTask.setOnSucceeded(event -> {
            loadingSpinner.setVisible(false);
            List<Transaction> loadedData = loadDataTask.getValue();

            ExpenseManager.getInstance().setTransactions(loadedData);

            System.out.println("Console log: Tải và giải mã xong " + (loadedData != null ? loadedData.size() : 0) + " giao dịch ngầm!");
            
            loadView("/fxml/DashboardView.fxml");
            
            // --- GỌI HÀM BẬT ALERT THEO YÊU CẦU CỦA NHÓM TRƯỞNG ---
            checkAndShowBillReminders();
        });

        loadDataTask.setOnFailed(event -> {
            loadingSpinner.setVisible(false);
            System.err.println("Console log: Lỗi giải mã ngầm! Mật khẩu sai hoặc file hỏng.");
            if (loadDataTask.getException() != null) {
                loadDataTask.getException().printStackTrace();
            }
        });

        Thread backgroundThread = new Thread(loadDataTask);
        backgroundThread.setDaemon(true);
        backgroundThread.start();
    }

    /**
     * Quét các hóa đơn định kỳ sắp đến hạn và bật Alert cảnh báo lên màn hình.
     */
    public void checkAndShowBillReminders() {
        ExpenseManager manager = ExpenseManager.getInstance();
        if (manager != null && manager.getTransactions() != null) {

            List<RecurringExpense> recurringList = new ArrayList<>();
            for (Transaction t : manager.getTransactions()) {
                if (t instanceof RecurringExpense) {
                    recurringList.add((RecurringExpense) t);
                }
            }

            List<String> reminders = billReminderService.getUpcomingReminders(recurringList, 5);

            if (!reminders.isEmpty()) {
                StringBuilder content = new StringBuilder();
                for (String msg : reminders) {
                    content.append(msg).append("\n");
                }

                Alert alert = new Alert(AlertType.WARNING);
                alert.setTitle("Nhắc Nhở Hóa Đơn Định Kỳ");
                alert.setHeaderText("CẢNH BÁO: Hóa đơn sắp đến hạn thanh toán!");
                alert.setContentText(content.toString());
                alert.showAndWait();
            }
        }
    }

    /**
     * Hàm tiện ích để nạp một file FXML và nhúng nó vào vùng contentArea ở giữa.
     */
    private void loadView(String fxmlPath) {
        try {
            URL fxmlLocation = getClass().getResource(fxmlPath);
            if (fxmlLocation == null) {
                System.err.println("Không tìm thấy file: " + fxmlPath);
                return;
            }

            Parent view = FXMLLoader.load(fxmlLocation);
            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);
            contentArea.getChildren().add(loadingSpinner);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}