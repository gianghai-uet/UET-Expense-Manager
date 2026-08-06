package com.expensemanager.controller;

import com.expensemanager.model.SavingGoal;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

public class SavingGoalController {

    @FXML private TextField goalNameField;
    @FXML private TextField targetAmountField;
    @FXML private ListView<SavingGoal> goalListView;

    private final ObservableList<SavingGoal> goals = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        goalListView.setItems(goals);
        // Custom cell hiển thị tên + ProgressBar cho mỗi mục tiêu
        goalListView.setCellFactory(list -> new ListCell<>() {
            private final ProgressBar progressBar = new ProgressBar();
            private final Label label = new Label();
            private final VBox container = new VBox(5, label, progressBar);

            @Override
            protected void updateItem(SavingGoal goal, boolean empty) {
                super.updateItem(goal, empty);
                if (empty || goal == null) {
                    setGraphic(null);
                } else {
                    label.setText(goal.toString());
                    progressBar.setProgress(goal.getProgressPercentage() / 100.0);
                    progressBar.setPrefWidth(250);
                    setGraphic(container);
                }
            }
        });
    }

    @FXML
    public void handleCreateGoal() {
        String name = goalNameField.getText();
        String amountText = targetAmountField.getText();

        if (name == null || name.isBlank() || amountText == null || amountText.isBlank()) {
            showAlert("Vui lòng nhập đầy đủ tên mục tiêu và số tiền.");
            return;
        }

        try {
            double target = Double.parseDouble(amountText);
            SavingGoal goal = new SavingGoal(
                    "SG" + (goals.size() + 1),
                    name,
                    target,
                    LocalDate.now().plusMonths(6) // deadline mặc định, có thể thêm DatePicker sau
            );
            goals.add(goal);
            goalListView.refresh();

            goalNameField.clear();
            targetAmountField.clear();
        } catch (NumberFormatException e) {
            showAlert("Số tiền không hợp lệ.");
        }
    }

    // Gọi hàm này khi người dùng trích tiền từ ví vào 1 mục tiêu cụ thể
    public void addFundsToGoal(SavingGoal goal, double amount) {
        goal.addAmount(amount);
        goalListView.refresh(); // cập nhật ProgressBar ngay lập tức
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING, message);
        alert.showAndWait();
    }
}