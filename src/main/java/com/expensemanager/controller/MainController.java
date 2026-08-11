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
import javafx.scene.image.Image;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.paint.CycleMethod;
import javafx.scene.SnapshotParameters;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.geometry.VPos;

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

    @FXML private javafx.scene.image.ImageView imgAvatar;
    @FXML private javafx.scene.control.Label lblUsername;
    @FXML private javafx.scene.control.Label lblRole;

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

        // ==========================================
        // CẬP NHẬT GIAO DIỆN THEO NGƯỜI DÙNG (DYNAMIC UI)
        // ==========================================
        if (lblUsername != null && username != null) {
            lblUsername.setText(username);
            lblUsername.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #2B3674;");
        }

        if (lblRole != null && username != null) {
            // Tự động phân quyền hiển thị chức danh trên giao diện
            if (username.equalsIgnoreCase("Giang A Hai") || username.equalsIgnoreCase("Giàng A Hải")) {
                lblRole.setText("Trưởng nhóm UET");
                lblRole.setStyle("-fx-border-color: #4318FF; -fx-text-fill: #4318FF; -fx-border-radius: 5; -fx-padding: 2 8 2 8; -fx-font-weight: bold;");
            } else {
                lblRole.setText("Thành viên");
                lblRole.setStyle("-fx-border-color: #A3AED0; -fx-text-fill: #A3AED0; -fx-border-radius: 5; -fx-padding: 2 8 2 8;");
            }
        }

        if (imgAvatar != null && username != null && !username.isEmpty()) {
            // Tự động tạo Avatar Gradient từ chữ cái đầu của user
            imgAvatar.setImage(createAvatar(username));
        }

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

            // --- GỌI HÀM BẬT ALERT THEO YÊU CẦU ---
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
     * Thuật toán tự động tạo Avatar Chữ cái bo tròn Gradient.
     */
    private Image createAvatar(String username) {
        String initial = username.substring(0, 1).toUpperCase();
        Canvas canvas = new Canvas(100, 100);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Vẽ nền Gradient bo tròn (Màu xanh tím công nghệ)
        LinearGradient gradient = new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#4318FF")),
                new Stop(1, Color.web("#00E5FF"))
        );
        gc.setFill(gradient);
        gc.fillOval(0, 0, 100, 100);

        // Vẽ chữ cái ở chính giữa
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("System", FontWeight.BOLD, 50));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.fillText(initial, 50, 50);

        // Xuất ra hình ảnh trong suốt
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return canvas.snapshot(params, null);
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