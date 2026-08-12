package com.expensemanager.controller;

import com.expensemanager.enums.TransactionType;
import com.expensemanager.model.Category;
import com.expensemanager.service.ExpenseManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import java.util.Optional;

public class CategoryController {

    @FXML private TextField nameTextField;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private TableView<Category> categoriesTableView;

    private ObservableList<Category> categoryList;

    @FXML
    public void initialize() {
        // Nạp các tùy chọn Thu và Chi vào hộp chọn loại danh mục.
        typeComboBox.getItems().addAll("Thu", "Chi");
        typeComboBox.getSelectionModel().select("Chi");

        // Thêm bộ lắng nghe để giới hạn độ dài văn bản nhập vào tối đa 100 ký tự.
        nameTextField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.length() > 100) {
                nameTextField.setText(oldValue);
            }
        });

        // Cấu hình các cột cho bảng hiển thị danh mục.
        setupTableColumns();

        // Tải dữ liệu từ hệ thống lên bảng.
        loadTableData();
    }

    private void setupTableColumns() {
        // Khởi tạo cột hiển thị tên danh mục.
        TableColumn<Category, String> nameColumn = new TableColumn<>("Tên danh mục");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameColumn.setPrefWidth(200);

        // Khởi tạo cột hiển thị phân loại (Thu hoặc Chi).
        TableColumn<Category, String> typeColumn = new TableColumn<>("Loại (Thu/Chi)");
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("typeName"));
        typeColumn.setPrefWidth(150);

        // Làm sạch các cột cũ và thêm cột mới vào bảng.
        categoriesTableView.getColumns().clear();
        categoriesTableView.getColumns().addAll(nameColumn, typeColumn);
    }

    private void loadTableData() {
        // Lấy danh sách danh mục từ bộ nhớ trung tâm và đưa vào danh sách quan sát.
        categoryList = FXCollections.observableArrayList(ExpenseManager.getInstance().getCategories());
        categoriesTableView.setItems(categoryList);
    }

    @FXML
    public void handleAddCategory() {
        try {
            // Loại bỏ khoảng trắng thừa ở hai đầu chuỗi nhập vào.
            String categoryName = nameTextField.getText().trim();
            if (categoryName.isEmpty()) {
                throw new IllegalArgumentException("Tên danh mục không được để trống!");
            }

            // Chuyển đổi lựa chọn trên giao diện thành kiểu Enum tương ứng.
            String typeString = typeComboBox.getValue();
            TransactionType transactionType = "Thu".equals(typeString) ? TransactionType.INCOME : TransactionType.EXPENSE;

            // Tạo đối tượng danh mục mới và thêm vào hệ thống.
            Category newCategory = new Category(categoryName, transactionType);
            ExpenseManager.getInstance().addCategory(newCategory);

            // Đồng bộ lại danh sách dữ liệu trên bảng.
            categoryList.setAll(ExpenseManager.getInstance().getCategories());

            // Thông báo thành công cho người dùng.
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã thêm danh mục: " + categoryName);

            // Xóa dữ liệu cũ trên ô nhập liệu để tiện cho lần thêm tiếp theo.
            nameTextField.clear();

        } catch (IllegalArgumentException e) {
            // Xử lý lỗi do người dùng nhập sai quy tắc.
            showAlert(Alert.AlertType.ERROR, "Lỗi nhập liệu", e.getMessage());
        } catch (Exception e) {
            // Bắt các lỗi hệ thống không lường trước được.
            showAlert(Alert.AlertType.ERROR, "Lỗi hệ thống", e.getMessage());
        }
    }

    @FXML
    public void handleDeleteCategory() {
        // Lấy ra danh mục đang được người dùng bấm chọn trên bảng.
        Category selectedCategory = categoriesTableView.getSelectionModel().getSelectedItem();

        // Kiểm tra nếu người dùng chưa chọn gì thì báo lỗi và dừng lại.
        if (selectedCategory == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng click chọn một danh mục trong bảng trước khi bấm Xóa!");
            return;
        }

        // Khởi tạo hộp thoại xác nhận để tránh người dùng xóa nhầm.
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Xác nhận xóa");
        confirmAlert.setHeaderText("Bạn có chắc chắn muốn xóa danh mục này?");
        confirmAlert.setContentText("Tên danh mục: " + selectedCategory.getName() + " (" + selectedCategory.getTypeName() + ")");

        // Đợi người dùng phản hồi và kiểm tra nếu họ chọn đồng ý.
        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                // Gỡ bỏ danh mục khỏi bộ nhớ trung tâm.
                ExpenseManager.getInstance().getCategories().remove(selectedCategory);

                // Cập nhật lại giao diện bảng ngay lập tức.
                categoryList.setAll(ExpenseManager.getInstance().getCategories());
                categoriesTableView.refresh();

                // Thông báo xóa thành công.
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã xóa danh mục thành công!");
            } catch (Exception e) {
                // Bắt lỗi nếu quá trình xóa gặp trục trặc.
                showAlert(Alert.AlertType.ERROR, "Lỗi Xóa Danh Mục", "Có lỗi xảy ra: " + e.getMessage());
            }
        }
    }

    // Hàm tiện ích giúp rút gọn việc tạo và hiển thị hộp thoại thông báo.
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}