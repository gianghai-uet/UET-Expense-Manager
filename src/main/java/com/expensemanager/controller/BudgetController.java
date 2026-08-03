package com.expensemanager.controller;

import com.expensemanager.model.Budget;
import com.expensemanager.service.ExpenseManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class BudgetController {

    @FXML private ComboBox<String> cbCategory;
    @FXML private TextField txtLimit;
    @FXML private ComboBox<String> cbPeriod;
    @FXML private TableView<Budget> tableBudgets;

    private ObservableList<Budget> budgetList;

    @FXML
    public void initialize() {
        // Nạp dữ liệu cho các hộp chọn
        cbCategory.getItems().addAll("Sức khỏe", "Giải trí", "Ăn uống", "Đi lại", "Giáo dục", "Khác");
        cbPeriod.getItems().addAll("MONTHLY", "WEEKLY", "YEARLY");
        cbPeriod.getSelectionModel().select("MONTHLY");

        setupTableColumns();
        loadTableData();
    }

    private void setupTableColumns() {
        // Cột Danh mục
        TableColumn<Budget, String> colCategory = new TableColumn<>("Danh mục");
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colCategory.setPrefWidth(120);

        // Cột Hạn mức
        TableColumn<Budget, String> colLimit = new TableColumn<>("Hạn mức");
        colLimit.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.format("%,.0f", cellData.getValue().getLimit()))
        );
        colLimit.setPrefWidth(120);

        // Cột Đã chi (Tính toán động bằng cách quét các giao dịch)
        TableColumn<Budget, String> colSpent = new TableColumn<>("Đã chi");
        colSpent.setCellValueFactory(cellData -> {
            double spent = ExpenseManager.getInstance().getSpentAmountByCategory(cellData.getValue().getCategory());
            return new SimpleStringProperty(String.format("%,.0f", spent));
        });
        colSpent.setPrefWidth(120);

        // Cột Tình trạng (Cảnh báo vượt quá)
        TableColumn<Budget, String> colStatus = new TableColumn<>("Tình trạng");
        colStatus.setCellValueFactory(cellData -> {
            Budget b = cellData.getValue();
            double spent = ExpenseManager.getInstance().getSpentAmountByCategory(b.getCategory());
            if (b.isExceeded(spent)) {
                return new SimpleStringProperty("VƯỢT NGÂN SÁCH!");
            }
            return new SimpleStringProperty("An toàn");
        });
        colStatus.setPrefWidth(150);

        tableBudgets.getColumns().clear();
        tableBudgets.getColumns().addAll(colCategory, colLimit, colSpent, colStatus);
    }

    private void loadTableData() {
        budgetList = FXCollections.observableArrayList(ExpenseManager.getInstance().getBudgets());
        tableBudgets.setItems(budgetList);
    }

    @FXML
    public void handleAddBudget() {
        try {
            if (cbCategory.getValue() == null) throw new Exception("Vui lòng chọn danh mục!");

            double limit = Double.parseDouble(txtLimit.getText());
            String period = cbPeriod.getValue();

            Budget newBudget = new Budget(cbCategory.getValue(), limit, period);
            ExpenseManager.getInstance().addBudget(newBudget);

            // Cập nhật lại bảng
            budgetList.setAll(ExpenseManager.getInstance().getBudgets());
            tableBudgets.refresh();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Thành công");
            alert.setHeaderText(null);
            alert.setContentText("Đã thiết lập ngân sách cho " + cbCategory.getValue());
            alert.showAndWait();

            txtLimit.clear();

        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Lỗi");
            alert.setContentText("Hạn mức phải là số!");
            alert.showAndWait();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Lỗi");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}