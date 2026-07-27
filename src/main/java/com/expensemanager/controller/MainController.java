package com.expensemanager.controller;

import java.io.IOException;
import java.net.URL;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.control.ProgressIndicator;
import javafx.concurrent.Task;

/**
 * Lớp điều khiển chính, chịu trách nhiệm chuyển đổi qua lại giữa các màn hình.
 */
public class MainController {

    @FXML
    private Button btnDashboard;

    @FXML
    private Button btnTransaction;

    @FXML
    private StackPane contentArea;

    // Ánh xạ vòng xoay loading từ Scene Builder
    @FXML
    private ProgressIndicator loadingSpinner;

    /**
     * Hàm initialize() sẽ tự động chạy ngay sau khi file FXML được nạp xong.
     */
    @FXML
    public void initialize() {
        // --- LOGIC ĐA LUỒNG (ISSUE #6) ---

        // Hiển thị vòng quay loading ban đầu
        loadingSpinner.setVisible(true);

        // Tạo tác vụ chạy ngầm giả lập việc đọc file (Tránh đơ giao diện)
        Task<Void> loadDataTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                // Tạm thời dùng Sleep để mô phỏng tải dữ liệu
                // (Sau khi các class Model và Storage hoàn thiện 100%, bạn sẽ đưa code đọc file thật vào đây)
                Thread.sleep(2000);
                return null;
            }
        };

        // Xử lý khi đọc dữ liệu thành công
        loadDataTask.setOnSucceeded(event -> {
            loadingSpinner.setVisible(false);
            System.out.println("Console log: Đọc file ngầm thành công! Mở Dashboard.");
            loadView("/fxml/DashboardView.fxml");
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
        backgroundThread.setDaemon(true); // Để luồng tự tắt khi đóng ứng dụng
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
    }

    /**
     * Hàm tiện ích để nạp một file FXML và nhúng nó vào vùng contentArea ở giữa.
     * @param fxmlPath Đường dẫn tới file FXML trong thư mục resources.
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

            // Phải thêm lại loadingSpinner vào để nó luôn nằm trên cùng (không bị clear mất)
            contentArea.getChildren().add(loadingSpinner);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}