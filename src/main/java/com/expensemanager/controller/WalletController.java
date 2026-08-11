package com.expensemanager.controller;

import com.expensemanager.model.BankAccount;
import com.expensemanager.model.CashWallet;
import com.expensemanager.model.Wallet;
import com.expensemanager.service.ExpenseManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class WalletController {

    @FXML private TextField txtName;
    @FXML private ComboBox<String> cbType;
    @FXML private TextField txtBalance;
    @FXML private TableView<Wallet> tableWallets;

    private ObservableList<Wallet> walletList;

    @FXML
    public void initialize() {
        cbType.getItems().addAll("Tiền mặt", "Tài khoản Ngân hàng");
        cbType.getSelectionModel().selectFirst();

        txtName.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.length() > 100) {
                txtName.setText(oldValue);
            }
        });

        setupTableColumns();
        loadTableData();
    }

    private void setupTableColumns() {
        TableColumn<Wallet, String> colName = new TableColumn<>("Tên ví");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colName.setPrefWidth(150);

        TableColumn<Wallet, String> colType = new TableColumn<>("Loại ví");
        colType.setCellValueFactory(cellData -> {
            Wallet w = cellData.getValue();
            if (w instanceof CashWallet) return new SimpleStringProperty("Tiền mặt");
            if (w instanceof BankAccount) return new SimpleStringProperty("Ngân hàng");
            return new SimpleStringProperty("Khác");
        });
        colType.setPrefWidth(120);

        TableColumn<Wallet, String> colBalance = new TableColumn<>("Số dư khả dụng");
        colBalance.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.format("%,.0f VND", cellData.getValue().getBalance()))
        );
        colBalance.setPrefWidth(150);

        tableWallets.getColumns().clear();
        tableWallets.getColumns().addAll(colName, colType, colBalance);
    }

    private void loadTableData() {
        walletList = FXCollections.observableArrayList(ExpenseManager.getInstance().getWallets());
        tableWallets.setItems(walletList);
    }

    @FXML
    public void handleAddWallet() {
        try {
            String name = txtName.getText().trim();
            if (name.isEmpty()) throw new Exception("Tên ví không được để trống!");

            double balance = Double.parseDouble(txtBalance.getText());

            // ==========================================================
            // LOGIC PHÒNG THỦ (DEFENSIVE PROGRAMMING): CHẶN TRÀN SỐ
            // ==========================================================
            if (balance < 0) {
                throw new Exception("Số dư ban đầu không được âm!");
            }
            if (balance > 25_000_000_000_000_000.0) {
                throw new Exception("Số dư quá lớn! Hệ thống chỉ hỗ trợ tối đa 25 Triệu Tỷ VND (25,000,000,000,000,000).");
            }

            String type = cbType.getValue();
            Wallet newWallet;

            // Áp dụng Factory Method Pattern
            String factoryType = "Tiền mặt".equals(type) ? "CASH" : "BANK";
            newWallet = com.expensemanager.service.WalletFactory.create(factoryType, name, balance);

            ExpenseManager.getInstance().addWallet(newWallet);
            walletList.setAll(ExpenseManager.getInstance().getWallets());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Thành công");
            alert.setHeaderText(null);
            alert.setContentText("Đã thêm ví: " + name);
            alert.showAndWait();

            txtName.clear();
            txtBalance.clear();

        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Lỗi");
            alert.setContentText("Số dư phải là một số hợp lệ (Không chứa chữ cái hoặc ký tự đặc biệt)!");
            alert.showAndWait();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Lỗi");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}