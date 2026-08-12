package com.expensemanager.controller;

import com.expensemanager.model.BankAccount;
import com.expensemanager.model.CashWallet;
import com.expensemanager.model.Wallet;
import com.expensemanager.service.ExpenseManager;
import com.expensemanager.service.WalletFactory;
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

public class WalletController {

    @FXML private TextField nameTextField;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private TextField balanceTextField;
    @FXML private TableView<Wallet> walletsTableView;

    private ObservableList<Wallet> walletList;

    @FXML
    public void initialize() {
        // Khởi tạo các tùy chọn loại ví hiển thị trên giao diện.
        typeComboBox.getItems().addAll("Tiền mặt", "Tài khoản Ngân hàng");
        typeComboBox.getSelectionModel().selectFirst();

        // Thêm bộ lắng nghe để giới hạn độ dài tên ví tối đa 100 ký tự nhằm chống spam.
        nameTextField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.length() > 100) {
                nameTextField.setText(oldValue);
            }
        });

        // Gọi hàm cấu hình các cột cho bảng hiển thị.
        setupTableColumns();

        // Gọi hàm tải dữ liệu ví lên bảng.
        loadTableData();
    }

    private void setupTableColumns() {
        // Khởi tạo cột hiển thị tên của ví.
        TableColumn<Wallet, String> nameColumn = new TableColumn<>("Tên ví");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameColumn.setPrefWidth(150);

        // Khởi tạo cột hiển thị phân loại ví và xác định loại dựa trên lớp đối tượng.
        TableColumn<Wallet, String> typeColumn = new TableColumn<>("Loại ví");
        typeColumn.setCellValueFactory(cellData -> {
            Wallet wallet = cellData.getValue();
            if (wallet instanceof CashWallet) {
                return new SimpleStringProperty("Tiền mặt");
            }
            if (wallet instanceof BankAccount) {
                return new SimpleStringProperty("Ngân hàng");
            }
            return new SimpleStringProperty("Khác");
        });
        typeColumn.setPrefWidth(120);

        // Khởi tạo cột hiển thị số dư và định dạng số có dấu phẩy phân cách.
        TableColumn<Wallet, String> balanceColumn = new TableColumn<>("Số dư khả dụng");
        balanceColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.format("%,.0f VND", cellData.getValue().getBalance()))
        );
        balanceColumn.setPrefWidth(150);

        // Xóa các cột mặc định cũ và thêm bộ cột mới đã cấu hình vào bảng.
        walletsTableView.getColumns().clear();
        walletsTableView.getColumns().addAll(nameColumn, typeColumn, balanceColumn);
    }

    private void loadTableData() {
        // Lấy danh sách ví từ bộ não trung tâm và nạp vào danh sách quan sát của JavaFX.
        walletList = FXCollections.observableArrayList(ExpenseManager.getInstance().getWallets());
        walletsTableView.setItems(walletList);
    }

    @FXML
    public void handleAddWallet() {
        try {
            // Lấy tên ví và loại bỏ khoảng trắng thừa ở hai đầu.
            String walletName = nameTextField.getText().trim();
            if (walletName.isEmpty()) {
                throw new IllegalArgumentException("Tên ví không được để trống!");
            }

            // Lấy số dư ban đầu người dùng nhập vào.
            double initialBalance = Double.parseDouble(balanceTextField.getText());

            // Áp dụng lập trình phòng thủ để chặn các giá trị tiền không hợp lý.
            if (initialBalance < 0) {
                throw new IllegalArgumentException("Số dư ban đầu không được âm!");
            }
            if (initialBalance > 25_000_000_000_000_000.0) {
                throw new IllegalArgumentException("Số dư quá lớn! Hệ thống chỉ hỗ trợ tối đa 25 Triệu Tỷ VND.");
            }

            // Xác định loại ví được chọn trên giao diện để chuẩn bị gọi Nhà máy.
            String selectedType = typeComboBox.getValue();
            String factoryType = "Tiền mặt".equals(selectedType) ? "CASH" : "BANK";

            // Gọi Nhà máy để tự động sản xuất đối tượng ví theo đúng chuẩn.
            Wallet newWallet = WalletFactory.create(factoryType, walletName, initialBalance);

            // Lưu ví mới vào hệ thống quản lý trung tâm.
            ExpenseManager.getInstance().addWallet(newWallet);

            // Cập nhật lại danh sách hiển thị trên bảng một cách đồng bộ.
            walletList.setAll(ExpenseManager.getInstance().getWallets());

            // Thông báo quá trình tạo ví đã hoàn tất thành công.
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã thêm ví: " + walletName);

            // Xóa nội dung trên form nhập liệu để sẵn sàng cho lần sử dụng sau.
            nameTextField.clear();
            balanceTextField.clear();

        } catch (NumberFormatException e) {
            // Bắt lỗi khi người dùng vô tình nhập chữ cái vào ô yêu cầu số.
            showAlert(Alert.AlertType.ERROR, "Lỗi định dạng", "Số dư phải là một số hợp lệ (Không chứa chữ cái hoặc ký tự đặc biệt)!");
        } catch (Exception e) {
            // Bắt và hiển thị các lỗi nghiệp vụ hoặc lỗi hệ thống khác.
            showAlert(Alert.AlertType.ERROR, "Lỗi tạo ví", e.getMessage());
        }
    }

    // Hàm tiện ích hỗ trợ hiển thị hộp thoại thông báo nhằm tái sử dụng mã nguồn.
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}