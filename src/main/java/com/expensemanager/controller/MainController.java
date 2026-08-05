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
import com.expensemanager.storage.CsvStorage;
import com.expensemanager.service.ExpenseManager;
import com.expensemanager.service.BillReminderService;

/**
 * Lớp điều khiển chính, chịu trách nhiệm chuyển đổi qua lại giữa các màn hình.
 */
public class MainController {

    @FXML
    private Button btnWallet;

    @FXML
    private Button btnDashboard;

    @FXML
    private Button btnTransaction;

    @FXML
    private StackPane contentArea;

    @FXML
    private Button btnBudget;

    @FXML
    private Button btnCategory;

    // Ánh xạ nút Quản lý Mục tiêu từ FXML
    @FXML
    private Button btnSavingGoal;

    @FXML
    private ProgressIndicator loadingSpinner;

    private BillReminderService billReminderService = new BillReminderService();

    /**
     * Hàm initialize() sẽ tự động chạy ngay sau khi file FXML được nạp xong.
     */
    @FXML
    public void initialize() {
        // --- LOGIC ĐA LUỒNG (ISSUE #6) ---

        // Hiển thị vòng quay loading ban đầu
        loadingSpinner.setVisible(true);

        // Tạo tác vụ chạy ngầm đọc file (Tránh đơ giao diện)
        Task<List<Transaction>> loadDataTask = new Task<>() {
            @Override
            protected List<Transaction> call() throws Exception {
                CsvStorage storage = new CsvStorage();

                // CỐ TÌNH làm chậm 1.5 giây để mô phỏng "Đọc file 10.000 dòng"
                Thread.sleep(1500);

                // Thực thi đọc file thật trong luồng ngầm
                return storage.load("transactions.csv");
            }
        };

        loadDataTask.setOnSucceeded(event -> {
            loadingSpinner.setVisible(false);

            List<Transaction> loadedData = loadDataTask.getValue();

            // Đưa dữ liệu vừa đọc được vào Singleton
            ExpenseManager.getInstance().setTransactions(loadedData);

            System.out.println("Console log: Tải xong " + (loadedData != null ? loadedData.size() : 0) + " giao dịch ngầm!");
            loadView("/fxml/DashboardView.fxml");

            // --- GỌI HÀM BẬT ALERT THEO YÊU CẦU CỦA NHÓM TRƯỞNG ---
            checkAndShowBillReminders();
        });

        // Xử lý khi đọc dữ liệu thất bại
        loadDataTask.setOnFailed(event -> {
            loadingSpinner.setVisible(false);
            System.err.println("Console log: Lỗi trong quá trình đọc file ngầm!");
            if (loadDataTask.getException() != null) {
                loadDataTask.getException().printStackTrace();
            }
        });

        // Khởi chạy luồng ngầm
        Thread backgroundThread = new Thread(loadDataTask);
        backgroundThread.setDaemon(true);
        backgroundThread.start();


        // --- GẮN SỰ KIỆN CHO CÁC NÚT BẤM MENU ---
        btnDashboard.setOnAction(event -> {
            System.out.println("Console log: Chuyển sang màn hình Dashboard");
            loadView("/fxml/DashboardView.fxml");
        });

        btnTransaction.setOnAction(event -> {
            System.out.println("Console log: Chuyển sang màn hình Quản lý Giao dịch");
            loadView("/fxml/TransactionView.fxml");
        });

        btnBudget.setOnAction( event -> {
            System.out.println("Console log: Chuyển sang màn hình Quản lý Ngân sách");
            loadView("/fxml/BudgetView.fxml");
        });

        btnWallet.setOnAction(event -> {
            System.out.println("Console log: Chuyển sang màn hình Quản lý Ví");
            loadView("/fxml/WalletView.fxml");
        });

        btnCategory.setOnAction(event -> loadView("/fxml/CategoryView.fxml"));

        // Bắt sự kiện cho nút Mục tiêu tiết kiệm (Issue 13)
        btnSavingGoal.setOnAction(event -> {
            System.out.println("Console log: Chuyển sang màn hình Quản lý Mục tiêu");
            loadView("/fxml/SavingGoalView.fxml");
        });
    }

    /**
     * Quét các hóa đơn định kỳ sắp đến hạn (trong vòng 5 ngày) và bật Alert cảnh báo lên màn hình.
     */
    public void checkAndShowBillReminders() {
        ExpenseManager manager = ExpenseManager.getInstance();
        if (manager != null && manager.getTransactions() != null) {

            // Tự lọc ra danh sách RecurringExpense từ danh sách Transaction tổng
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

            // Xóa màn hình cũ và đè màn hình mới lên
            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);

            // Phải thêm lại loadingSpinner vào để nó luôn nằm trên cùng (không bị đè mất)
            contentArea.getChildren().add(loadingSpinner);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}