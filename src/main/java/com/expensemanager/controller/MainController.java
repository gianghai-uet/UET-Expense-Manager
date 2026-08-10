package com.expensemanager.controller;

import java.io.IOException;
import java.net.URL;
import java.util.List;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.control.ProgressIndicator;
import javafx.concurrent.Task;

import com.expensemanager.model.Transaction;
import com.expensemanager.storage.SecureCsvStorage;
import com.expensemanager.storage.Storage;
import com.expensemanager.service.ExpenseManager;

/**
 * Lớp điều khiển chính, chịu trách nhiệm chuyển đổi qua lại giữa các màn hình.
 */
public class MainController {

    @FXML private Button btnDashboard;
    @FXML private Button btnTransaction;
    @FXML private StackPane contentArea;
    @FXML private ProgressIndicator loadingSpinner;

    private String currentUser;
    private String currentPassword;
    private Storage secureStorage;

    /**
     * Hàm initialize() sẽ tự động chạy ngay sau khi file FXML được nạp xong.
     */
    @FXML
    public void initialize() {
        // --- GẮN SỰ KIỆN CHO CÁC NÚT BẤM MENU ---
        btnDashboard.setOnAction(event -> {
            System.out.println("Console log: Chuyển sang màn hình Dashboard");
            loadView("/fxml/DashboardView.fxml");
        });

        btnTransaction.setOnAction(event -> {
            System.out.println("Console log: Chuyển sang màn hình Quản lý Giao dịch");
            loadView("/fxml/TransactionView.fxml");
        });

        // Không đọc dữ liệu ở đây nữa, vì lúc này chưa nhận được username từ màn hình đăng nhập
    }

    /**
     * Hàm này được LoginController gọi tự động truyền dữ liệu sang
     */
    public void setCurrentUser(String username, String password) {
        this.currentUser = username;
        this.currentPassword = password;

        System.out.println("Đang nạp dữ liệu bảo mật cho user: " + username);

        // --- BẮT ĐẦU LUỒNG NGẦM ĐỌC DỮ LIỆU ĐA NGƯỜI DÙNG (KẾT HỢP ISSUE 6 & ISSUE 15) ---
        loadingSpinner.setVisible(true);

        Task<List<Transaction>> loadDataTask = new Task<>() {
            @Override
            protected List<Transaction> call() throws Exception {
                // 1. Tạo đường dẫn file riêng cho user này
                String filePath = "data/" + username + "_transactions.csv";

                // 2. Khởi tạo công cụ đọc file bảo mật bằng mật khẩu người dùng
                secureStorage = new SecureCsvStorage(password);

                // 3. CỐ TÌNH làm chậm 1.5 giây để mô phỏng (Giữ nguyên của Issue 6)
                Thread.sleep(1500);

                // 4. Giải mã và nạp file
                return secureStorage.load(filePath);
            }
        };

        // Khi đọc thành công
        loadDataTask.setOnSucceeded(event -> {
            loadingSpinner.setVisible(false);
            List<Transaction> loadedData = loadDataTask.getValue();

            // Đưa dữ liệu vừa đọc được vào hệ thống trung tâm
            ExpenseManager.getInstance().setTransactions(loadedData);

            // LƯU Ý: Nếu ExpenseManager của bạn có hàm setStorage, hãy mở comment dòng dưới để lưu file bảo mật sau này
            // ExpenseManager.getInstance().setStorage(secureStorage);

            System.out.println("Console log: Tải và giải mã xong " + (loadedData != null ? loadedData.size() : 0) + " giao dịch ngầm!");

            // Nạp xong dữ liệu mới mở màn hình Dashboard
            loadView("/fxml/DashboardView.fxml");
        });

        // Khi đọc thất bại (Sai mật khẩu, file hỏng)
        loadDataTask.setOnFailed(event -> {
            loadingSpinner.setVisible(false);
            System.err.println("Console log: Lỗi giải mã ngầm! Mật khẩu sai hoặc file hỏng.");
            if (loadDataTask.getException() != null) {
                loadDataTask.getException().printStackTrace();
            }
        });

        // Khởi chạy luồng ngầm
        Thread backgroundThread = new Thread(loadDataTask);
        backgroundThread.setDaemon(true);
        backgroundThread.start();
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