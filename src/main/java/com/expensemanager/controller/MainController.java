package com.expensemanager.controller;

import com.expensemanager.model.RecurringExpense;
import com.expensemanager.model.Transaction;
import com.expensemanager.service.BillReminderService;
import com.expensemanager.service.ExpenseManager;
import com.expensemanager.storage.SecureCsvStorage;
import com.expensemanager.storage.StorageContext;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.VPos;
import javafx.scene.Parent;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Lớp điều khiển trung tâm, chịu trách nhiệm quản lý thanh điều hướng và nạp các màn hình chức năng.
 */
public class MainController {

    @FXML private ImageView avatarImageView;
    @FXML private Label usernameLabel;
    @FXML private Label roleLabel;

    @FXML private Button dashboardButton;
    @FXML private Button transactionButton;
    @FXML private Button walletButton;
    @FXML private Button budgetButton;
    @FXML private Button categoryButton;
    @FXML private Button savingGoalButton;

    @FXML private StackPane contentArea;
    @FXML private ProgressIndicator loadingSpinner;

    private String currentUser;
    private String currentPassword;
    private final BillReminderService billReminderService = new BillReminderService();

    @FXML
    public void initialize() {
        // Gọi hàm thiết lập sự kiện chuyển trang cho các nút bấm menu.
        setupMenuActions();
    }

    private void setupMenuActions() {
        // Gắn sự kiện click để nạp các file giao diện FXML tương ứng vào vùng hiển thị giữa màn hình.
        dashboardButton.setOnAction(event -> loadView("/fxml/DashboardView.fxml"));
        transactionButton.setOnAction(event -> loadView("/fxml/TransactionView.fxml"));
        budgetButton.setOnAction(event -> loadView("/fxml/BudgetView.fxml"));
        walletButton.setOnAction(event -> loadView("/fxml/WalletView.fxml"));
        categoryButton.setOnAction(event -> loadView("/fxml/CategoryView.fxml"));
        savingGoalButton.setOnAction(event -> loadView("/fxml/SavingGoalView.fxml"));
    }

    /**
     * Hàm này đóng vai trò như một trạm thu nhận dữ liệu từ màn hình Đăng nhập truyền sang.
     */
    public void setCurrentUser(String username, String password) {
        this.currentUser = username;
        this.currentPassword = password;

        // Tiến hành cập nhật các thông tin cá nhân lên thanh giao diện bên trái.
        updateUserInterface(username);

        // Kích hoạt luồng chạy ngầm để tải và giải mã dữ liệu tránh làm đơ ứng dụng.
        startBackgroundDataLoading(username, password);
    }

    private void updateUserInterface(String username) {
        // Kiểm tra và hiển thị tên người dùng với định dạng in đậm.
        if (usernameLabel != null && username != null) {
            usernameLabel.setText(username);
            usernameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #2B3674;");
        }

        // Gọi hàm phân quyền để gắn mác chức danh cho tài khoản.
        assignUserRole(username);

        // Vẽ và nạp ảnh đại diện dựa trên chữ cái đầu tiên của tên.
        if (avatarImageView != null && username != null && !username.isEmpty()) {
            avatarImageView.setImage(createAvatar(username));
        }
    }

    private void assignUserRole(String username) {
        if (roleLabel == null || username == null) return;

        // Tự động nhận diện Trưởng nhóm và cấp nhãn hiển thị màu xanh lam nổi bật.
        if ("Giàng A Hải".equalsIgnoreCase(username) || "Giang A Hai".equalsIgnoreCase(username)) {
            roleLabel.setText("Trưởng nhóm UET");
            roleLabel.setStyle("-fx-border-color: #4318FF; -fx-text-fill: #4318FF; -fx-border-radius: 5; -fx-padding: 2 8 2 8; -fx-font-weight: bold;");
        } else {
            // Các tài khoản thông thường sẽ nhận nhãn Thành viên với màu xám trung tính.
            roleLabel.setText("Thành viên");
            roleLabel.setStyle("-fx-border-color: #A3AED0; -fx-text-fill: #A3AED0; -fx-border-radius: 5; -fx-padding: 2 8 2 8;");
        }
    }

    private void startBackgroundDataLoading(String username, String password) {
        // Hiển thị vòng xoay tải dữ liệu báo hiệu cho người dùng biết hệ thống đang làm việc.
        loadingSpinner.setVisible(true);

        // Khởi tạo một tác vụ nền để thực hiện việc đọc và giải mã file CSV.
        Task<List<Transaction>> loadDataTask = new Task<>() {
            @Override
            protected List<Transaction> call() throws Exception {
                String filePath = "data/" + username + "_transactions.csv";

                // Áp dụng Strategy Pattern để thiết lập chiến lược lưu trữ có tính năng bảo mật mật khẩu.
                StorageContext context = new StorageContext(new SecureCsvStorage(password));

                // Giả lập độ trễ để hiển thị hiệu ứng mượt mà khi xử lý file lớn.
                Thread.sleep(1500);
                return context.load(filePath);
            }
        };

        // Lắng nghe sự kiện khi luồng tải dữ liệu hoàn thành xuất sắc.
        loadDataTask.setOnSucceeded(event -> {
            loadingSpinner.setVisible(false);

            // Lấy kết quả danh sách giao dịch từ tác vụ nền và nạp vào Bộ não trung tâm.
            List<Transaction> loadedData = loadDataTask.getValue();
            ExpenseManager.getInstance().setTransactions(loadedData);

            // Tự động mở màn hình Tổng quan sau khi dữ liệu đã sẵn sàng.
            loadView("/fxml/DashboardView.fxml");

            // Kích hoạt tính năng quét và cảnh báo các hóa đơn định kỳ.
            checkAndShowBillReminders();
        });

        // Xử lý sự kiện khi việc tải dữ liệu gặp trục trặc do sai mật khẩu hoặc file bị hỏng.
        loadDataTask.setOnFailed(event -> {
            loadingSpinner.setVisible(false);
            Throwable exception = loadDataTask.getException();

            // Hiển thị thông báo lỗi đàng hoàng thay vì chỉ in lỗi ngầm ra màn hình Console.
            showAlert(Alert.AlertType.ERROR, "Lỗi giải mã dữ liệu",
                    "Không thể tải dữ liệu của bạn. Chi tiết: " + (exception != null ? exception.getMessage() : "Lỗi không xác định."));
        });

        // Đưa tác vụ vào một Thread độc lập và cấu hình Daemon để Thread tự tắt khi phần mềm đóng.
        Thread backgroundThread = new Thread(loadDataTask);
        backgroundThread.setDaemon(true);
        backgroundThread.start();
    }

    /**
     * Thuật toán vẽ Avatar chữ cái với hiệu ứng Gradient màu sắc hiện đại.
     */
    private Image createAvatar(String username) {
        String initialLetter = username.substring(0, 1).toUpperCase();
        Canvas canvas = new Canvas(100, 100);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Cấu hình dải màu Gradient từ Xanh tím đậm sang Xanh ngọc lam rực rỡ.
        LinearGradient gradient = new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#4318FF")),
                new Stop(1, Color.web("#00E5FF"))
        );

        // Vẽ hình nền tròn lấp đầy toàn bộ vùng Canvas.
        gc.setFill(gradient);
        gc.fillOval(0, 0, 100, 100);

        // Căn chỉnh vị trí và vẽ chữ cái đại diện màu trắng nằm chính giữa hình nền tròn.
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("System", FontWeight.BOLD, 50));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.fillText(initialLetter, 50, 50);

        // Chụp lại bản vẽ với thông số nền trong suốt để tạo thành ảnh Image thực thụ.
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return canvas.snapshot(params, null);
    }

    /**
     * Hàm quét và bật cảnh báo nếu có bất kỳ hóa đơn định kỳ nào sắp vượt quá thời hạn thanh toán.
     */
    public void checkAndShowBillReminders() {
        ExpenseManager manager = ExpenseManager.getInstance();

        // Đảm bảo dữ liệu tồn tại trước khi tiến hành quét hệ thống.
        if (manager != null && manager.getTransactions() != null) {

            // Áp dụng Java 8 Stream API để lọc danh sách, chỉ giữ lại các giao dịch thuộc kiểu định kỳ.
            List<RecurringExpense> recurringList = manager.getTransactions().stream()
                    .filter(t -> t instanceof RecurringExpense)
                    .map(t -> (RecurringExpense) t)
                    .collect(Collectors.toList());

            // Xin danh sách các lời nhắc từ dịch vụ BillReminder với giới hạn cảnh báo trước 5 ngày.
            List<String> reminders = billReminderService.getUpcomingReminders(recurringList, 5);

            // Bật hộp thoại cảnh báo nếu danh sách nhắc nhở có nội dung.
            if (!reminders.isEmpty()) {
                StringBuilder contentBuilder = new StringBuilder();
                for (String message : reminders) {
                    contentBuilder.append(message).append("\n");
                }

                showAlert(Alert.AlertType.WARNING, "Cảnh Báo Hóa Đơn", contentBuilder.toString());
            }
        }
    }

    /**
     * Hàm tiện ích quản lý việc chuyển đổi giao diện trong khung vực nội dung.
     */
    private void loadView(String fxmlPath) {
        try {
            // Xác định đường dẫn tuyệt đối tới file giao diện cần mở.
            URL fxmlLocation = getClass().getResource(fxmlPath);
            if (fxmlLocation == null) {
                showAlert(Alert.AlertType.ERROR, "Lỗi Hệ Thống", "Không tìm thấy file giao diện: " + fxmlPath);
                return;
            }

            // Tiến hành dịch file giao diện FXML thành cấu trúc màn hình thực tế.
            Parent view = FXMLLoader.load(fxmlLocation);

            // Dọn sạch màn hình cũ và nạp giao diện mới vào vùng hiển thị.
            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);

            // Đảm bảo vòng xoay tải dữ liệu luôn nằm ở lớp trên cùng (Z-index cao nhất).
            contentArea.getChildren().add(loadingSpinner);

        } catch (IOException e) {
            // Bắt lỗi nếu quá trình nạp file gặp sự cố hỏng hóc hoặc thiếu thư viện.
            showAlert(Alert.AlertType.ERROR, "Lỗi Tải Giao Diện", "Chi tiết lỗi: " + e.getMessage());
        }
    }

    // Hàm tái sử dụng để sinh hộp thoại cảnh báo, giúp mã nguồn sạch và tuân thủ DRY.
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}