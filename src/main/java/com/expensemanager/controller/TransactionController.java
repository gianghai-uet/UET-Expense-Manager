package com.expensemanager.controller;

import com.expensemanager.enums.Period;
import com.expensemanager.enums.TransactionType;
import com.expensemanager.model.Transaction;
import com.expensemanager.model.Income;
import com.expensemanager.model.Expense;
import com.expensemanager.model.Wallet;
import com.expensemanager.service.ExpenseManager;
import com.expensemanager.service.ExchangeRateService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.text.DecimalFormat;

public class TransactionController {

    @FXML private TextField txtSearch;
    @FXML private TextField txtAmount;
    @FXML private ComboBox<String> cbCurrency;
    @FXML private DatePicker dpDate;
    @FXML private ComboBox<String> cbWallet;
    @FXML private ComboBox<String> cbType;
    @FXML private ComboBox<String> cbCategory;
    @FXML private TextField tfNote;
    @FXML private CheckBox chkRecurring; // CheckBox Định kỳ

    @FXML private Button btnAdd;
    @FXML private Button btnEdit;
    @FXML private Button btnDelete;

    @FXML private TableView<Transaction> tableTransactions;

    private ObservableList<Transaction> transactionList;

    @FXML
    public void initialize() {
        if (cbCurrency != null) {
            cbCurrency.getItems().addAll("VND", "USD", "EUR", "JPY", "KRW");
            cbCurrency.getSelectionModel().selectFirst();
        }

        cbType.getItems().addAll("Thu", "Chi");
        cbType.setPromptText("Chọn loại...");
        cbCategory.setPromptText("Chọn danh mục...");

        // Ẩn Checkbox đi mặc định (Chỉ hiện khi chọn Chi)
        if (chkRecurring != null) chkRecurring.setVisible(false);

        cbType.valueProperty().addListener((obs, oldVal, newVal) -> {
            cbCategory.getItems().clear();
            TransactionType typeToFilter = "Thu".equals(newVal) ? TransactionType.INCOME : TransactionType.EXPENSE;
            for (com.expensemanager.model.Category c : ExpenseManager.getInstance().getCategories()) {
                if (c.getType() == typeToFilter) {
                    cbCategory.getItems().add(c.getName());
                }
            }
            cbCategory.getSelectionModel().clearSelection();

            // XỬ LÝ ẨN/HIỆN CHECKBOX ĐỊNH KỲ
            if (chkRecurring != null) {
                if ("Chi".equals(newVal)) {
                    chkRecurring.setVisible(true);
                } else {
                    chkRecurring.setVisible(false);
                    chkRecurring.setSelected(false);
                }
            }
        });

        dpDate.setValue(LocalDate.now());
        dpDate.setEditable(false);

        cbWallet.getItems().clear();
        for (Wallet w : ExpenseManager.getInstance().getWallets()) {
            cbWallet.getItems().add(w.getName());
        }
        if (!cbWallet.getItems().isEmpty()) {
            cbWallet.getSelectionModel().selectFirst();
        }

        // ==========================================
        // BỘ LỌC CHỐNG SPAM: Giới hạn 100 ký tự cho Ghi chú (Thêm mới)
        // ==========================================
        if (tfNote != null) {
            tfNote.textProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue != null && newValue.length() > 100) {
                    tfNote.setText(oldValue);
                }
            });
        }

        setupTableColumns();
        loadTableData();
    }

    private void setupTableColumns() {
        TableColumn<Transaction, LocalDate> colDate = new TableColumn<>("Ngày");
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colDate.setPrefWidth(90);

        TableColumn<Transaction, String> colCategory = new TableColumn<>("Danh mục");
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colCategory.setPrefWidth(100);

        TableColumn<Transaction, Double> colAmount = new TableColumn<>("Số tiền (VND)");
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colAmount.setPrefWidth(120);

        colAmount.setCellFactory(column -> new TableCell<Transaction, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    DecimalFormat df = new DecimalFormat("#.##");
                    if (amount >= 1_000_000_000) {
                        setText(df.format(amount / 1_000_000_000) + " Tỷ");
                    } else if (amount >= 1_000_000) {
                        setText(df.format(amount / 1_000_000) + " Triệu");
                    } else if (amount >= 1_000) {
                        setText(df.format(amount / 1_000) + " Nghìn");
                    } else {
                        setText(df.format(amount) + " Đồng");
                    }
                }
            }
        });

        TableColumn<Transaction, String> colWallet = new TableColumn<>("Nguồn tiền");
        colWallet.setCellValueFactory(new PropertyValueFactory<>("wallet"));
        colWallet.setPrefWidth(100);

        TableColumn<Transaction, TransactionType> colType = new TableColumn<>("Loại");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setPrefWidth(80);

        TableColumn<Transaction, String> colNote = new TableColumn<>("Ghi chú");
        colNote.setCellValueFactory(new PropertyValueFactory<>("note"));
        colNote.setPrefWidth(200);

        tableTransactions.getColumns().clear();
        tableTransactions.getColumns().addAll(colDate, colCategory, colAmount, colWallet, colType, colNote);
    }

    private void loadTableData() {
        transactionList = FXCollections.observableArrayList(ExpenseManager.getInstance().getTransactions());
        FilteredList<Transaction> filteredData = new FilteredList<>(transactionList, b -> true);

        if (txtSearch != null) {
            txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
                filteredData.setPredicate(transaction -> {
                    if (newValue == null || newValue.isEmpty()) return true;
                    String lowerCaseFilter = newValue.toLowerCase();
                    if (transaction.getCategory().toLowerCase().contains(lowerCaseFilter)) return true;
                    else if (transaction.getNote() != null && transaction.getNote().toLowerCase().contains(lowerCaseFilter)) return true;
                    else if (transaction.getWallet() != null && transaction.getWallet().toLowerCase().contains(lowerCaseFilter)) return true;
                    else if (String.valueOf(transaction.getAmount()).contains(lowerCaseFilter)) return true;
                    else if (transaction.getDate() != null && transaction.getDate().toString().contains(lowerCaseFilter)) return true;
                    return false;
                });
            });
        }

        SortedList<Transaction> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tableTransactions.comparatorProperty());
        tableTransactions.setItems(sortedData);
    }

    @FXML
    public void handleAddTransaction() {
        try {
            if (cbWallet.getValue() == null) throw new Exception("Vui lòng chọn Ví thanh toán!");
            if (cbType.getValue() == null) throw new Exception("Vui lòng chọn Loại giao dịch (Thu/Chi) trước!");
            if (cbCategory.getValue() == null) throw new Exception("Vui lòng chọn Danh mục giao dịch!");

            double originalAmount = Double.parseDouble(txtAmount.getText());
            if (originalAmount <= 0) throw new Exception("Số tiền phải lớn hơn 0!");

            String currency = cbCurrency.getValue();

            if ("VND".equals(currency)) {
                executeSaveTransaction(originalAmount, originalAmount, currency, 1.0);
            } else {
                btnAdd.setDisable(true);
                btnAdd.setText("Đang quy đổi...");

                CompletableFuture.supplyAsync(() -> {
                            return ExchangeRateService.convertToVND(originalAmount, currency);
                        }).thenAcceptAsync(finalAmountInVND -> {
                            double rate = finalAmountInVND / originalAmount;
                            executeSaveTransaction(finalAmountInVND, originalAmount, currency, rate);
                            btnAdd.setDisable(false);
                            btnAdd.setText("[ Thêm ]");
                        }, Platform::runLater)
                        .exceptionally(ex -> {
                            Platform.runLater(() -> {
                                showAlert(Alert.AlertType.ERROR, "Lỗi hệ thống", "Có lỗi xảy ra: " + ex.getMessage());
                                btnAdd.setDisable(false);
                                btnAdd.setText("[ Thêm ]");
                            });
                            return null;
                        });
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Số tiền phải là số hợp lệ!");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", e.getMessage());
        }
    }

    private void executeSaveTransaction(double amountInVND, double originalAmount, String currency, double rate) {
        try {
            String walletName = cbWallet.getValue();
            LocalDate date = dpDate.getValue();
            String typeStr = cbType.getValue();
            String category = cbCategory.getValue();
            String noteInput = (tfNote != null && tfNote.getText() != null) ? tfNote.getText() : "";

            String finalNote = noteInput;
            if (!"VND".equals(currency)) {
                String rateInfo = String.format(" (Gốc: %.2f %s - Tỷ giá: %,.0f)", originalAmount, currency, rate);
                finalNote += rateInfo;
            }

            TransactionType type = typeStr.equals("Thu") ? TransactionType.INCOME : TransactionType.EXPENSE;
            boolean isExpense = (type == TransactionType.EXPENSE);

            Wallet selectedWallet = null;
            for (Wallet w : ExpenseManager.getInstance().getWallets()) {
                if (w.getName().equals(walletName)) {
                    selectedWallet = w;
                    break;
                }
            }
            if (selectedWallet == null) throw new Exception("Không tìm thấy dữ liệu ví!");

            double realCurrentBalance = selectedWallet.getBalance();
            Transaction newTransaction;
            String id = UUID.randomUUID().toString();

            // =================================================================
            // ỨNG DỤNG ĐA HÌNH: Khởi tạo RecurringExpense nếu Checkbox được tick
            // =================================================================
            if (type == TransactionType.INCOME) {
                newTransaction = new Income(id, amountInVND, date, finalNote, category, walletName, "Tiền mặt");
            } else {
                if (chkRecurring != null && chkRecurring.isSelected()) {
                    // Tạo Giao dịch Định kỳ, thay "MONTHLY" thành Period.MONTHLY
                    finalNote += " [🔄 Định kỳ Hằng tháng]";
                    newTransaction = new com.expensemanager.model.RecurringExpense(id, amountInVND, date, finalNote, category, walletName, "Chuyển khoản", Period.MONTHLY);
                } else {
                    // Tạo Giao dịch Chi thông thường
                    newTransaction = new Expense(id, amountInVND, date, finalNote, category, walletName, "Chuyển khoản");
                }
            }

            ExpenseManager.getInstance().addTransaction(newTransaction, realCurrentBalance, isExpense);

            if (isExpense) {
                selectedWallet.withdraw(amountInVND);
            } else {
                selectedWallet.deposit(amountInVND);
            }

            transactionList.setAll(ExpenseManager.getInstance().getTransactions());
            tableTransactions.refresh();

            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Giao dịch hoàn tất! Đã cập nhật số dư cho ví: " + walletName);

            txtAmount.clear();
            if (tfNote != null) tfNote.clear();
            cbCategory.getSelectionModel().clearSelection();
            if (chkRecurring != null) chkRecurring.setSelected(false); // Reset lại checkbox

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi xử lý", e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    public void handleEditTransaction() {
        Transaction selected = tableTransactions.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng click chọn một giao dịch trong bảng trước khi bấm Sửa!");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Sửa Giao dịch");
        dialog.setHeaderText("Đang sửa giao dịch: " + selected.getCategory() + " (" + selected.getType() + ")");
        ButtonType saveBtn = new ButtonType("Lưu thay đổi", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField editAmount = new TextField(String.format("%.0f", selected.getAmount()));
        DatePicker editDate = new DatePicker(selected.getDate());
        TextField editNote = new TextField(selected.getNote());

        // ==========================================
        // BỘ LỌC CHỐNG SPAM: Giới hạn 100 ký tự cho Ghi chú (Chỉnh sửa)
        // ==========================================
        editNote.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.length() > 100) {
                editNote.setText(oldValue);
            }
        });

        editDate.setEditable(false);

        grid.add(new Label("Số tiền mới (VND):"), 0, 0);
        grid.add(editAmount, 1, 0);
        grid.add(new Label("Ngày mới:"), 0, 1);
        grid.add(editDate, 1, 1);
        grid.add(new Label("Ghi chú mới:"), 0, 2);
        grid.add(editNote, 1, 2);
        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == saveBtn) {
            try {
                double newAmount = Double.parseDouble(editAmount.getText());
                if (newAmount <= 0) throw new Exception("Số tiền mới phải lớn hơn 0!");

                Wallet wallet = null;
                for (Wallet w : ExpenseManager.getInstance().getWallets()) {
                    if (w.getName().equals(selected.getWallet())) {
                        wallet = w;
                        break;
                    }
                }
                if (wallet == null) throw new Exception("Lỗi nghiêm trọng: Không tìm thấy ví!");

                if (selected.getType() == TransactionType.EXPENSE) {
                    wallet.deposit(selected.getAmount());
                    try {
                        wallet.withdraw(newAmount);
                    } catch (Exception e) {
                        wallet.withdraw(selected.getAmount());
                        throw e;
                    }
                } else {
                    wallet.withdraw(selected.getAmount());
                    wallet.deposit(newAmount);
                }

                ExpenseManager.getInstance().getTransactions().remove(selected);
                Transaction newTransaction;

                // Giữ nguyên tính chất định kỳ nếu nó đang là định kỳ
                if (selected.getType() == TransactionType.INCOME) {
                    newTransaction = new Income(selected.getId(), newAmount, editDate.getValue(), editNote.getText(), selected.getCategory(), selected.getWallet(), "Đã chỉnh sửa");
                } else {
                    if (selected instanceof com.expensemanager.model.RecurringExpense) {
                        // Thay "MONTHLY" thành Period.MONTHLY
                        newTransaction = new com.expensemanager.model.RecurringExpense(selected.getId(), newAmount, editDate.getValue(), editNote.getText(), selected.getCategory(), selected.getWallet(), "Đã chỉnh sửa", Period.MONTHLY);
                    } else {
                        newTransaction = new Expense(selected.getId(), newAmount, editDate.getValue(), editNote.getText(), selected.getCategory(), selected.getWallet(), "Đã chỉnh sửa");
                    }
                }

                ExpenseManager.getInstance().addTransaction(newTransaction, wallet.getBalance(), selected.getType() == TransactionType.EXPENSE);
                transactionList.setAll(ExpenseManager.getInstance().getTransactions());
                tableTransactions.refresh();
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã cập nhật giao dịch thành công!");

            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Số tiền phải là số hợp lệ (Không chứa chữ)!");
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi Cập nhật", e.getMessage());
            }
        }
    }

    @FXML
    public void handleDeleteTransaction() {
        Transaction selected = tableTransactions.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng click chọn một giao dịch trong bảng trước khi bấm Xóa!");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Xác nhận xóa");
        confirmAlert.setHeaderText("Bạn có chắc chắn muốn xóa giao dịch này?");
        confirmAlert.setContentText("Chi tiết: " + selected.getCategory() + " - " + String.format("%,.0f VND", selected.getAmount()));

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                Wallet wallet = null;
                for (Wallet w : ExpenseManager.getInstance().getWallets()) {
                    if (w.getName().equals(selected.getWallet())) {
                        wallet = w;
                        break;
                    }
                }
                if (wallet == null) throw new Exception("Không tìm thấy ví để hoàn tiền!");

                if (selected.getType() == TransactionType.EXPENSE) wallet.deposit(selected.getAmount());
                else wallet.withdraw(selected.getAmount());

                ExpenseManager.getInstance().removeTransaction(selected);
                transactionList.setAll(ExpenseManager.getInstance().getTransactions());
                tableTransactions.refresh();
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã xóa giao dịch và hoàn tất cập nhật lại số dư ví!");

            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi Xóa Giao dịch", e.getMessage());
            }
        }
    }
}