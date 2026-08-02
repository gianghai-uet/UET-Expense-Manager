package com.expensemanager.controller;

import com.expensemanager.enums.TransactionType;
import com.expensemanager.model.Transaction;
import com.expensemanager.model.Income;
import com.expensemanager.model.Expense;
import com.expensemanager.service.ExpenseManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.util.UUID;
import java.text.DecimalFormat;

public class TransactionController {

    @FXML private TextField txtAmount;
    @FXML private DatePicker dpDate;
    @FXML private ComboBox<String> cbType;
    @FXML private ComboBox<String> cbCategory;
    @FXML private TextField tfNote;

    @FXML private TableView<Transaction> tableTransactions;
    private ObservableList<Transaction> transactionList;

    @FXML
    public void initialize() {
        // 1. THIẾT LẬP Ô CHỌN LOẠI VÀ DANH MỤC
        cbType.getItems().addAll("Thu", "Chi");
        cbType.setPromptText("Chọn loại...");
        cbCategory.setPromptText("Chọn danh mục...");

        // Xử lý logic: Chọn Thu/Chi thì Danh mục mới xuất hiện các lựa chọn tương ứng
        cbType.valueProperty().addListener((obs, oldVal, newVal) -> {
            cbCategory.getItems().clear(); // Dọn dẹp danh mục cũ

            if ("Thu".equals(newVal)) {
                cbCategory.getItems().addAll("Lương", "Quà tặng", "Khác");
            } else if ("Chi".equals(newVal)) {
                cbCategory.getItems().addAll("Sức khỏe", "Giải trí", "Ăn uống", "Đi lại", "Giáo dục", "Khác");
            }

            // Xóa lựa chọn hiện tại nếu người dùng đổi Loại giữa chừng
            cbCategory.getSelectionModel().clearSelection();
        });

        // 2. KHÓA VÀ GỢI Ý
        dpDate.setValue(LocalDate.now());
        dpDate.setEditable(false);
        txtAmount.setPromptText("Ví dụ: 50000");
        tfNote.setPromptText("Nhập ghi chú (Không bắt buộc)...");

        // 3. THIẾT LẬP BẢNG DỮ LIỆU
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

        // --- TÙY CHỈNH CỘT SỐ TIỀN HIỂN THỊ CHỮ (Nghìn, Triệu) ---
        TableColumn<Transaction, Double> colAmount = new TableColumn<>("Số tiền");
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colAmount.setPrefWidth(120);

        colAmount.setCellFactory(column -> new TableCell<Transaction, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    // Định dạng số loại bỏ số 0 thừa (vd: 1.5 Triệu thay vì 1.50 Triệu)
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

        TableColumn<Transaction, TransactionType> colType = new TableColumn<>("Loại");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setPrefWidth(80);

        TableColumn<Transaction, String> colNote = new TableColumn<>("Ghi chú");
        colNote.setCellValueFactory(new PropertyValueFactory<>("note"));
        colNote.setPrefWidth(120);

        tableTransactions.getColumns().clear();
        tableTransactions.getColumns().addAll(colDate, colCategory, colAmount, colType, colNote);
    }

    private void loadTableData() {
        transactionList = FXCollections.observableArrayList(ExpenseManager.getInstance().getTransactions());
        tableTransactions.setItems(transactionList);
    }

    @FXML
    public void handleAddTransaction() {
        try {
            // Chặn lỗi người dùng quên chọn Thu/Chi hoặc Danh mục
            if (cbType.getValue() == null) {
                throw new Exception("Vui lòng chọn Loại giao dịch (Thu/Chi) trước!");
            }
            if (cbCategory.getValue() == null) {
                throw new Exception("Vui lòng chọn Danh mục giao dịch!");
            }

            double amount = Double.parseDouble(txtAmount.getText());
            if (amount <= 0) {
                throw new Exception("Số tiền phải lớn hơn 0!");
            }

            LocalDate date = dpDate.getValue();
            String typeStr = cbType.getValue();
            String category = cbCategory.getValue();
            String note = (tfNote != null && tfNote.getText() != null) ? tfNote.getText() : "";

            TransactionType type = typeStr.equals("Thu") ? TransactionType.INCOME : TransactionType.EXPENSE;
            boolean isExpense = (type == TransactionType.EXPENSE);

            double mockCurrentBalance = 10000000;
            Transaction newTransaction;
            String id = UUID.randomUUID().toString();
            String defaultWallet = "Ví chính";

            if (type == TransactionType.INCOME) {
                newTransaction = new Income(id, amount, date, note, category, defaultWallet, "Tiền mặt");
            } else {
                newTransaction = new Expense(id, amount, date, note, category, defaultWallet, "Tiền mặt");
            }

            ExpenseManager.getInstance().addTransaction(newTransaction, mockCurrentBalance, isExpense);
            transactionList.setAll(ExpenseManager.getInstance().getTransactions());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Thành công");
            alert.setHeaderText(null);
            alert.setContentText("Đã thêm giao dịch: " + category + " thành công!");
            alert.showAndWait();

            // Khôi phục lại giao diện để nhập cái mới
            txtAmount.clear();
            if (tfNote != null) tfNote.clear();
            cbCategory.getSelectionModel().clearSelection(); // Reset danh mục

        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Lỗi");
            alert.setContentText("Số tiền phải là số hợp lệ!");
            alert.showAndWait();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Lỗi nhập liệu");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}