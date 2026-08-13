package com.expensemanager.view;

import com.expensemanager.service.ExpenseManager;
import com.expensemanager.storage.CsvStorage;
import com.expensemanager.storage.StorageContext;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Lớp trung tâm chịu trách nhiệm nạp giao diện và quản lý vòng đời của phần mềm.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Nạp file thiết kế giao diện đăng nhập từ thư mục tài nguyên.
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/LoginView.fxml"));
        Scene scene = new Scene(root, 1000, 700);

        // Thiết lập tiêu đề và hiển thị cửa sổ phần mềm lên màn hình.
        primaryStage.setTitle("Phần Mềm Quản Lý Chi Tiêu (Expense Manager)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() throws Exception {
        System.out.println("[Hệ thống] Nhận lệnh đóng phần mềm, tiến hành kích hoạt tính năng sao lưu dự phòng.");

        // Khởi tạo một tác vụ nền để lưu trữ dữ liệu tránh làm treo hệ thống khi tắt.
        Task<Void> saveTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                // Kiểm tra xem hệ thống có dữ liệu để lưu hay không trước khi thực thi.
                if (ExpenseManager.getInstance().getTransactions() != null && !ExpenseManager.getInstance().getTransactions().isEmpty()) {
                    // Áp dụng mẫu thiết kế Strategy để lưu file dưới dạng CSV rỗng (không mã hóa) làm bản sao lưu dự phòng cục bộ.
                    StorageContext storageContext = new StorageContext(new CsvStorage());

                    // Tạo độ trễ nhỏ để đảm bảo các luồng hệ thống khác đã nhả tài nguyên.
                    Thread.sleep(1000);

                    storageContext.save(ExpenseManager.getInstance().getTransactions(), "transactions_backup.csv");
                    System.out.println("[Hệ thống] Hoàn tất quá trình sao lưu dữ liệu ngầm an toàn.");
                } else {
                    System.out.println("[Hệ thống] Không có dữ liệu để sao lưu.");
                }
                return null;
            }
        };

        // Kích hoạt luồng sao lưu và ép hệ thống chờ tối đa 3 giây trước khi tắt hẳn.
        Thread saveThread = new Thread(saveTask);
        saveThread.start();
        saveThread.join(3000);
    }

    public static void main(String[] args) {
        // Lệnh kích hoạt luồng sự kiện của giao diện JavaFX.
        launch(args);
    }
}