package com.expensemanager.controller;

import com.expensemanager.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    // Khởi tạo dịch vụ xử lý logic đăng nhập và đăng ký tài khoản.
    private final AuthService authService = new AuthService();

    @FXML
    public void handleLogin() {
        // Lấy thông tin tài khoản, mật khẩu và loại bỏ khoảng trắng thừa ở hai đầu.
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Kiểm tra tính hợp lệ của dữ liệu đầu vào trước khi gửi đi xác thực.
        if (username.isBlank() || password.isBlank()) {
            errorLabel.setText("Vui lòng nhập đầy đủ tài khoản và mật khẩu.");
            errorLabel.setStyle("-fx-text-fill: #e74c3c;"); // Chuyển chữ sang màu đỏ.
            return;
        }

        // Gọi dịch vụ kiểm tra thông tin đăng nhập với cơ sở dữ liệu.
        if (authService.login(username, password)) {
            // Xóa thông báo lỗi trên màn hình.
            errorLabel.setText("");

            // Mở màn hình chính, truyền mật khẩu vào để làm chìa khóa giải mã file.
            openMainApp(username, password);
        } else {
            // Hiển thị cảnh báo nếu người dùng nhập sai thông tin.
            errorLabel.setText("Sai tài khoản hoặc mật khẩu!");
            errorLabel.setStyle("-fx-text-fill: #e74c3c;"); // Chuyển chữ sang màu đỏ.
        }
    }

    @FXML
    public void handleRegister() {
        // Lấy thông tin người dùng nhập vào.
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Chặn việc đăng ký nếu người dùng để trống thông tin.
        if (username.isBlank() || password.isBlank()) {
            errorLabel.setText("Vui lòng nhập đầy đủ thông tin để đăng ký.");
            errorLabel.setStyle("-fx-text-fill: #e74c3c;"); // Chuyển chữ sang màu đỏ.
            return;
        }

        // Gọi dịch vụ tạo tài khoản mới và nhận kết quả trả về.
        boolean isSuccess = authService.register(username, password);

        // Cập nhật thông báo lên màn hình tùy theo kết quả đăng ký.
        if (isSuccess) {
            errorLabel.setText("Đăng ký thành công! Hãy bấm Đăng nhập.");
            errorLabel.setStyle("-fx-text-fill: #2ecc71;"); // Đổi màu chữ sang xanh lá báo hiệu thành công.
        } else {
            errorLabel.setText("Tên đăng nhập đã tồn tại, vui lòng chọn tên khác.");
            errorLabel.setStyle("-fx-text-fill: #e74c3c;"); // Đổi màu chữ sang đỏ báo hiệu lỗi.
        }
    }

    private void openMainApp(String username, String password) {
        try {
            // Xác định vị trí file thiết kế giao diện chính của phần mềm.
            URL fxmlLocation = getClass().getResource("/fxml/MainLayout.fxml");
            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();

            // Lấy ra bộ điều khiển của màn hình chính để tiến hành truyền dữ liệu.
            MainController mainController = loader.getController();

            // Truyền tên và mật khẩu sang hệ thống chính để giải mã dữ liệu an toàn.
            mainController.setCurrentUser(username, password);

            // Lấy cửa sổ phần mềm hiện tại và thay thế giao diện đăng nhập bằng giao diện chính.
            Stage currentStage = (Stage) usernameField.getScene().getWindow();
            currentStage.setScene(new Scene(root));

            // Cá nhân hóa tiêu đề phần mềm trên thanh Taskbar theo tên người dùng.
            currentStage.setTitle("Quản Lý Chi Tiêu - " + username);

            // Đặt cửa sổ ra chính giữa màn hình để mang lại trải nghiệm tốt nhất.
            currentStage.centerOnScreen();

        } catch (Exception e) {
            // Ghi nhận lỗi lên màn hình nếu file FXML bị hỏng hoặc mất tích.
            errorLabel.setText("Lỗi nghiêm trọng: Không thể mở giao diện chính.");
            errorLabel.setStyle("-fx-text-fill: #e74c3c;");

            // Hiển thị hộp thoại chi tiết lỗi cho người dùng thay vì in ngầm ra Console.
            showAlert(Alert.AlertType.ERROR, "Lỗi khởi động", "Chi tiết lỗi: " + e.getMessage());
        }
    }

    // Hàm tiện ích giúp hiển thị hộp thoại thông báo chuyên nghiệp.
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}