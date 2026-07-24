package com.expensemanager.controller;

import java.io.IOException;
import java.net.URL;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.cgit checkout mainontrol.Button;
import javafx.scene.layout.StackPane;

/**
 * Lớp điều khiển chính, chịu trách nhiệm chuyển đổi qua lại giữa các màn hình.
 */
public class MainController {

    // Các biến này được ánh xạ trực tiếp với fx:id bên Scene Builder
    @FXML
    private Button btnDashboard;

    @FXML
    private Button btnTransaction;

    @FXML
    private StackPane contentArea;

    /**
     * Hàm initialize() sẽ tự động chạy ngay sau khi file FXML được nạp xong.
     */
    @FXML
    public void initialize() {
        // Gắn sự kiện cho Dashboard
        btnDashboard.setOnAction(event -> {
            System.out.println("Console log: Chuyển sang màn hình Dashboard");
            loadView("/fxml/DashboardView.fxml");
        });

        // Gắn sự kiện cho Giao dịch
        btnTransaction.setOnAction(event -> {
            System.out.println("Console log: Chuyển sang màn hình Quản lý Giao dịch");
            loadView("/fxml/TransactionView.fxml");
        });

        // Mặc định load màn hình Dashboard khi vừa mở App.
        loadView("/fxml/DashboardView.fxml");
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

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}