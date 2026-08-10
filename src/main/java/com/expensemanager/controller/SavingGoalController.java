package com.expensemanager.controller;

import com.expensemanager.model.SavingGoal;
import com.expensemanager.model.Wallet;
import com.expensemanager.service.ExpenseManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.UUID;

public class SavingGoalController {

    // Các biến cho form Thêm Mục tiêu
    @FXML private TextField txtName;
    @FXML private TextField txtTargetAmount;
    @FXML private DatePicker dpDeadline;

    // Các biến cho form Trích tiền
    @FXML private ComboBox<String> cbGoal;
    @FXML private ComboBox<String> cbWallet;
    @FXML private TextField txtTransferAmount;

    @FXML private TableView<SavingGoal> tableGoals;
    private ObservableList<SavingGoal> goalList;

    @FXML
    public void initialize() {
        dpDeadline.setValue(LocalDate.now().plusMonths(1));

        // ==========================================
        // KHÓA NHẬP TAY ĐỂ TRÁNH LỖI FORMAT NGÀY THÁNG
        // ==========================================
        dpDeadline.setEditable(false);

        setupTableColumns();
        loadData();
    }

    private void setupTableColumns() {
        TableColumn<SavingGoal, String> colName = new TableColumn<>("Tên Mục tiêu");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colName.setPrefWidth(150);

        TableColumn<SavingGoal, String> colTarget = new TableColumn<>("Mục tiêu");
        colTarget.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.format("%,.0f", cellData.getValue().getTargetAmount()))
        );
        colTarget.setPrefWidth(120);

        TableColumn<SavingGoal, String> colCurrent = new TableColumn<>("Đã gom được");
        colCurrent.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.format("%,.0f", cellData.getValue().getCurrentAmount()))
        );
        colCurrent.setPrefWidth(120);

        // HIỂN THỊ THANH TIẾN TRÌNH (PROGRESS BAR)
        TableColumn<SavingGoal, Double> colProgress = new TableColumn<>("Tiến độ");
        colProgress.setCellValueFactory(new PropertyValueFactory<>("progressPercentage"));
        colProgress.setPrefWidth(150);

        colProgress.setCellFactory(column -> new TableCell<SavingGoal, Double>() {
            private final ProgressBar progressBar = new ProgressBar();
            private final VBox container = new VBox(progressBar);

            {
                progressBar.setMaxWidth(Double.MAX_VALUE);
                container.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Double progress, boolean empty) {
                super.updateItem(progress, empty);
                if (empty || progress == null) {
                    setGraphic(null);
                } else {
                    // ProgressBar nhận tỷ lệ từ 0.0 đến 1.0
                    progressBar.setProgress(progress / 100.0);

                    // Thêm logic tự đổi màu sang xanh lá nếu hoàn thành 100%
                    if (progress >= 100.0) {
                        progressBar.setStyle("-fx-accent: #2ecc71;");
                    } else {
                        progressBar.setStyle("-fx-accent: #3498db;");
                    }
                    setGraphic(container);
                }
            }
        });

        tableGoals.getColumns().clear();
        tableGoals.getColumns().addAll(colName, colTarget, colCurrent, colProgress);
    }

    private void loadData() {
        goalList = FXCollections.observableArrayList(ExpenseManager.getInstance().getSavingGoals());
        tableGoals.setItems(goalList);

        // Nạp dữ liệu vào các ComboBox trích tiền
        cbGoal.getItems().clear();
        for (SavingGoal g : ExpenseManager.getInstance().getSavingGoals()) {
            if (!g.isCompleted()) { // Chỉ nạp các mục tiêu chưa hoàn thành
                cbGoal.getItems().add(g.getName());
            }
        }

        cbWallet.getItems().clear();
        for (Wallet w : ExpenseManager.getInstance().getWallets()) {
            cbWallet.getItems().add(w.getName());
        }
    }

    @FXML
    public void handleAddGoal() {
        try {
            String name = txtName.getText().trim();
            if (name.isEmpty()) throw new Exception("Vui lòng nhập tên mục tiêu!");

            double targetAmount = Double.parseDouble(txtTargetAmount.getText());
            LocalDate deadline = dpDeadline.getValue();
            if (deadline == null) throw new Exception("Vui lòng chọn ngày hết hạn!");

            SavingGoal newGoal = new SavingGoal(UUID.randomUUID().toString(), name, targetAmount, deadline);
            ExpenseManager.getInstance().addSavingGoal(newGoal);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Thành công");
            alert.setHeaderText(null);
            alert.setContentText("Đã thêm mục tiêu: " + name);
            alert.showAndWait();

            txtName.clear();
            txtTargetAmount.clear();
            loadData(); // Cập nhật lại cả bảng và hộp chọn

        } catch (NumberFormatException e) {
            showAlert("Lỗi", "Số tiền phải là một số hợp lệ!");
        } catch (Exception e) {
            showAlert("Lỗi", e.getMessage());
        }
    }

    @FXML
    public void handleTransfer() {
        try {
            if (cbGoal.getValue() == null) throw new Exception("Vui lòng chọn Mục tiêu cần nạp tiền!");
            if (cbWallet.getValue() == null) throw new Exception("Vui lòng chọn Ví nguồn!");

            double amount = Double.parseDouble(txtTransferAmount.getText());

            // Gọi hàm trích tiền từ Bộ não (Sẽ tự động bắt lỗi nếu ví không đủ tiền)
            ExpenseManager.getInstance().transferToSavingGoal(cbGoal.getValue(), cbWallet.getValue(), amount);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Thành công");
            alert.setHeaderText(null);
            alert.setContentText("Trích tiền thành công! Thanh tiến trình đã được cập nhật.");
            alert.showAndWait();

            txtTransferAmount.clear();

            // Refresh bảng để ProgressBar tự chạy lên
            tableGoals.refresh();
            loadData();

        } catch (NumberFormatException e) {
            showAlert("Lỗi", "Số tiền trích phải là số hợp lệ!");
        } catch (Exception e) {
            showAlert("Lỗi Trích tiền", e.getMessage());
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}