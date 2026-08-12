package com.expensemanager.controller;

import com.expensemanager.model.Budget;
import com.expensemanager.service.ExpenseManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class BudgetController {

    @FXML private ComboBox<String> categoryComboBox;
    @FXML private TextField limitTextField;
    @FXML private ComboBox<String> periodComboBox;
    @FXML private TableView<Budget> budgetsTableView;

    private ObservableList<Budget> budgetList;

    @FXML
    public void initialize() {
        // Nạp dữ liệu mặc định cho các hộp chọn trên giao diện.
        categoryComboBox.getItems().addAll("Sức khỏe", "Giải trí", "Ăn uống", "Đi lại", "Giáo dục", "Khác");
        periodComboBox.getItems().addAll("MONTHLY", "WEEKLY", "YEARLY");
        periodComboBox.getSelectionModel().select("MONTHLY");

        // Hàm thiết lập cấu trúc cột cho bảng dữ liệu.
        setupTableColumns();

        // Hàm tải dữ liệu ngân sách hiển thị lên bảng.
        loadTableData();
    }

    private void setupTableColumns() {
        // Khởi tạo cột hiển thị tên danh mục chi tiêu.
        TableColumn<Budget, String> categoryColumn = new TableColumn<>("Danh mục");
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        categoryColumn.setPrefWidth(120);

        // Khởi tạo cột hiển thị giới hạn ngân sách được phép chi tiêu.
        TableColumn<Budget, String> limitColumn = new TableColumn<>("Hạn mức");
        limitColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.format("%,.0f", cellData.getValue().getLimit()))
        );
        limitColumn.setPrefWidth(120);

        // Khởi tạo cột tính toán tự động số tiền đã thực chi.
        TableColumn<Budget, String> spentColumn = new TableColumn<>("Đã chi");
        spentColumn.setCellValueFactory(cellData -> {
            double spentAmount = ExpenseManager.getInstance().getSpentAmountByCategory(cellData.getValue().getCategory());
            return new SimpleStringProperty(String.format("%,.0f", spentAmount));
        });
        spentColumn.setPrefWidth(120);

        // Khởi tạo cột cảnh báo tình trạng ngân sách hiện tại.
        TableColumn<Budget, String> statusColumn = new TableColumn<>("Tình trạng");
        statusColumn.setCellValueFactory(cellData -> {
            Budget currentBudget = cellData.getValue();
            double spentAmount = ExpenseManager.getInstance().getSpentAmountByCategory(currentBudget.getCategory());

            // Kiểm tra nếu số tiền đã chi vượt quá hạn mức cho phép.
            if (currentBudget.isExceeded(spentAmount)) {
                return new SimpleStringProperty("VƯỢT NGÂN SÁCH!");
            }
            return new SimpleStringProperty("An toàn");
        });
        statusColumn.setPrefWidth(150);

        // Xóa các cột cũ và cập nhật lại toàn bộ cột mới vào bảng.
        budgetsTableView.getColumns().clear();
        budgetsTableView.getColumns().addAll(categoryColumn, limitColumn, spentColumn, statusColumn);
    }

    private void loadTableData() {
        // Lấy danh sách ngân sách từ hệ thống trung tâm và nạp vào danh sách quan sát.
        budgetList = FXCollections.observableArrayList(ExpenseManager.getInstance().getBudgets());
        budgetsTableView.setItems(budgetList);
    }

    @FXML
    public void handleAddBudget() {
        try {
            // Kiểm tra xem người dùng đã chọn danh mục hay chưa.
            if (categoryComboBox.getValue() == null) {
                throw new IllegalArgumentException("Vui lòng chọn danh mục!");
            }

            // Lấy thông tin giới hạn tiền và chu kỳ từ giao diện người dùng.
            double budgetLimit = Double.parseDouble(limitTextField.getText());
            String budgetPeriod = periodComboBox.getValue();

            // Khởi tạo đối tượng ngân sách mới.
            Budget newBudget = new Budget(categoryComboBox.getValue(), budgetLimit, budgetPeriod);

            // Lưu ngân sách mới vào hệ thống quản lý trung tâm.
            ExpenseManager.getInstance().addBudget(newBudget);

            // Cập nhật lại dữ liệu hiển thị trên bảng một cách đồng bộ.
            budgetList.setAll(ExpenseManager.getInstance().getBudgets());
            budgetsTableView.refresh();

            // Hiển thị thông báo thành công cho người dùng.
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã thiết lập ngân sách cho " + categoryComboBox.getValue());

            // Xóa trắng ô nhập liệu để chuẩn bị cho lần nhập tiếp theo.
            limitTextField.clear();

        } catch (NumberFormatException e) {
            // Xử lý lỗi nếu người dùng nhập chữ cái vào ô yêu cầu nhập số.
            showAlert(Alert.AlertType.ERROR, "Lỗi định dạng", "Hạn mức ngân sách phải là số hợp lệ!");
        } catch (Exception e) {
            // Xử lý các lỗi ngoại lệ nghiệp vụ khác có thể xảy ra trong quá trình thêm.
            showAlert(Alert.AlertType.ERROR, "Lỗi hệ thống", e.getMessage());
        }
    }

    // Hàm hỗ trợ hiển thị hộp thoại thông báo nhằm giảm thiểu việc lặp mã nguồn.
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}