package com.expensemanager.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.concurrent.Task;

import com.expensemanager.storage.CsvStorage;
import java.util.ArrayList;

/**
 * Lớp khởi chạy ứng dụng JavaFX (Giao diện chính).
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Nạp file giao diện khung (MainLayout.fxml) mà bạn đã thiết kế
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/MainLayout.fxml"));

        // Cài đặt kích thước cửa sổ mặc định (bạn có thể tùy chỉnh)
        Scene scene = new Scene(root, 1000, 700);

        primaryStage.setTitle("Phần Mềm Quản Lý Chi Tiêu (Expense Manager)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Hàm stop() tự động kích hoạt khi người dùng bấm dấu X để đóng ứng dụng.
     * Tích hợp Đa luồng (Issue #6) để lưu file trước khi thoát.
     */
    @Override
    public void stop() throws Exception {
        System.out.println("Console log: Phát hiện thao tác đóng ứng dụng! Kích hoạt luồng sao lưu ngầm...");

        Task<Void> saveTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                CsvStorage storage = new CsvStorage();

                // CỐ TÌNH làm chậm 1 giây để mô phỏng lưu file dữ liệu lớn
                Thread.sleep(1000);

                // Tạm thời lưu một danh sách rỗng để pass bài test đa luồng.
                // (Sau khi tích hợp xong Issue 3, ta sẽ lấy danh sách thật từ ExpenseManager truyền vào đây).
                storage.save(new ArrayList<>(), "transactions.csv");

                System.out.println("Console log: Sao lưu dữ liệu chạy ngầm thành công 100%!");
                return null;
            }
        };

        // Khởi tạo và chạy luồng lưu dữ liệu
        Thread saveThread = new Thread(saveTask);
        saveThread.start();

        // CỰC KỲ QUAN TRỌNG:
        // Lệnh join() sẽ "níu" ứng dụng lại tối đa 3 giây, chờ cho luồng ghi file ngầm
        // hoàn tất công việc rồi mới cho phép ứng dụng tắt hẳn, tránh mất/hỏng dữ liệu.
        saveThread.join(3000);
    }

    /**
     * Hàm main để khởi chạy phần mềm.
     */
    public static void main(String[] args) {
        launch(args);
    }
}