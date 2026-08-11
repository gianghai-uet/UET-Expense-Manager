package com.expensemanager.controller;

import com.expensemanager.enums.TransactionType;
import com.expensemanager.model.Category;
import com.expensemanager.service.ExpenseManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.util.Optional;

public class CategoryController {

    @FXML private TextField txtName;
    @FXML private ComboBox<String> cbType;
    @FXML private TableView<Category> tableCategories;

    private ObservableList<Category> categoryList;

    @FXML
    public void initialize() {
        cbType.getItems().addAll("Thu", "Chi");
        cbType.getSelectionModel().select("Chi");

        txtName.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.length() > 100) {
                txtName.setText(oldValue); // Nếu vượt quá 100, ép quay về giá trị cũ
            }
        });

        setupTableColumns();
        loadTableData();
    }

    private void setupTableColumns() {
        TableColumn<Category, String> colName = new TableColumn<>("Tên danh mục");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colName.setPrefWidth(200);

        TableColumn<Category, String> colType = new TableColumn<>("Loại (Thu/Chi)");
        colType.setCellValueFactory(new PropertyValueFactory<>("typeName"));
        colType.setPrefWidth(150);

        tableCategories.getColumns().clear();
        tableCategories.getColumns().addAll(colName, colType);
    }

    private void loadTableData() {
        categoryList = FXCollections.observableArrayList(ExpenseManager.getInstance().getCategories());
        tableCategories.setItems(categoryList);
    }

    @FXML
    public void handleAddCategory() {
        try {
            String name = txtName.getText().trim();
            if (name.isEmpty()) throw new Exception("Tên danh mục không được để trống!");

            String typeStr = cbType.getValue();
            TransactionType type = "Thu".equals(typeStr) ? TransactionType.INCOME : TransactionType.EXPENSE;

            Category newCat = new Category(name, type);
            ExpenseManager.getInstance().addCategory(newCat);

            // Cập nhật lại bảng
            categoryList.setAll(ExpenseManager.getInstance().getCategories());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Thành công");
            alert.setHeaderText(null);
            alert.setContentText("Đã thêm danh mục: " + name);
            alert.showAndWait();

            txtName.clear();

        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Lỗi");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    // ==========================================================
    // --- BỔ SUNG LOGIC XÓA DANH MỤC (CÓ CẢNH BÁO XÁC NHẬN)  ---
    // ==========================================================
    @FXML
    public void handleDeleteCategory() {
        // 1. Lấy dòng dữ liệu đang được click chọn trên bảng
        Category selected = tableCategories.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Cảnh báo");
            alert.setHeaderText(null);
            alert.setContentText("Vui lòng click chọn một danh mục trong bảng trước khi bấm Xóa!");
            alert.showAndWait();
            return;
        }

        // 2. Hiển thị hộp thoại cảnh báo để tránh bấm nhầm
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Xác nhận xóa");
        confirmAlert.setHeaderText("Bạn có chắc chắn muốn xóa danh mục này?");
        confirmAlert.setContentText("Tên danh mục: " + selected.getName() + " (" + selected.getTypeName() + ")");

        // 3. Nếu người dùng chọn "OK", tiến hành xóa khỏi hệ thống
        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                // Xóa khỏi bộ nhớ của ExpenseManager
                ExpenseManager.getInstance().getCategories().remove(selected);

                // Cập nhật lại dữ liệu hiển thị trên bảng
                categoryList.setAll(ExpenseManager.getInstance().getCategories());
                tableCategories.refresh();

                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Thành công");
                successAlert.setHeaderText(null);
                successAlert.setContentText("Đã xóa danh mục thành công!");
                successAlert.showAndWait();
            } catch (Exception e) {
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Lỗi Xóa Danh Mục");
                errorAlert.setContentText("Có lỗi xảy ra: " + e.getMessage());
                errorAlert.showAndWait();
            }
        }
    }
}