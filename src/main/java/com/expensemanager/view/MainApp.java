package com.expensemanager.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.concurrent.Task;

import com.expensemanager.storage.CsvStorage;
import com.expensemanager.service.ExpenseManager;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/LoginView.fxml"));
        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setTitle("Phần Mềm Quản Lý Chi Tiêu (Expense Manager)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() throws Exception {
        System.out.println("Console log: Đóng ứng dụng! Kích hoạt lưu dữ liệu...");

        Task<Void> saveTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                // Áp dụng Strategy Pattern
                com.expensemanager.storage.StorageContext storageContext = new com.expensemanager.storage.StorageContext(new CsvStorage());
                Thread.sleep(1000);
                storageContext.save(ExpenseManager.getInstance().getTransactions(), "transactions.csv");

                System.out.println("Console log: Lưu ngầm thành công!");
                return null;
            }
        };

        Thread saveThread = new Thread(saveTask);
        saveThread.start();
        saveThread.join(3000);
    }

    public static void main(String[] args) {
        launch(args);
    }
}