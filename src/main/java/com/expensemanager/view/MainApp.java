package com.expensemanager.view;

import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Lớp khởi chạy chính của ứng dụng Quản lý chi tiêu.
 * Thiết lập và hiển thị giao diện đồ họa người dùng bằng JavaFX.
 */
public class MainApp extends Application {

    private static final int WINDOW_WIDTH = 800;
    private static final int WINDOW_HEIGHT = 600;
    private static final String APP_TITLE = "Expense Manager";

    /**
     * Điểm vào của vòng đời ứng dụng JavaFX.
     *
     * @param primaryStage Cửa sổ chính.
     * @throws Exception Nếu xảy ra lỗi trong quá trình nạp file FXML.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        URL fxmlLocation = getClass().getResource("/fxml/MainLayout.fxml");

        if (fxmlLocation == null) {
            throw new IllegalStateException(
                    "Không tìm thấy file MainLayout.fxml. Kiểm tra lại thư mục resources!");
        }

        Parent root = FXMLLoader.load(fxmlLocation);
        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);

        primaryStage.setTitle(APP_TITLE);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Phương thức main để khởi động chương trình.
     *
     * @param args Các tham số dòng lệnh đầu vào.
     */
    public static void main(String[] args) {
        launch(args);
    }
}