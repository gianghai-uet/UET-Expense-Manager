package com.expensemanager.controller;

import com.expensemanager.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    public void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (authService.login(username, password)) {
            errorLabel.setText("");
            openMainApp(username, password); // password dùng làm khóa giải mã dữ liệu
        } else {
            errorLabel.setText("Sai tài khoản hoặc mật khẩu!");
        }
    }

    @FXML
    public void handleRegister() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isBlank() || password.isBlank()) {
            errorLabel.setText("Vui lòng nhập đầy đủ thông tin.");
            return;
        }

        boolean success = authService.register(username, password);
        errorLabel.setText(success ? "Đăng ký thành công! Hãy đăng nhập." : "Tên đăng nhập đã tồn tại.");
    }

    private void openMainApp(String username, String password) {
        try {
            // SỬA DÒNG NÀY: Nạp bộ khung MainLayout thay vì DashboardView
            URL fxmlLocation = getClass().getResource("/fxml/MainLayout.fxml");
            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();

            // Truyền username và password sang MainController
            MainController controller = loader.getController();
            controller.setCurrentUser(username, password);

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Quản Lý Chi Tiêu - " + username); // Đổi tiêu đề app theo tên user
        } catch (Exception e) {
            errorLabel.setText("Lỗi khi mở ứng dụng chính.");
            e.printStackTrace();
        }
    }
}