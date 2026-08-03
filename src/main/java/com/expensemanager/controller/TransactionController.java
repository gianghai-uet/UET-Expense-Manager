package com.expensemanager.controller;

import com.expensemanager.enums.TransactionType;
import com.expensemanager.model.Transaction;
import com.expensemanager.model.Income;
import com.expensemanager.model.Expense;
import com.expensemanager.model.Wallet;
import com.expensemanager.service.ExpenseManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import java.text.DecimalFormat;

public class TransactionController {

    @FXML private TextField txtAmount;
    @FXML private DatePicker dpDate;
    @FXML private ComboBox<String> cbWallet;
    @FXML private ComboBox<String> cbType;
    @FXML private ComboBox<String> cbCategory;
    @FXML private TextField tfNote;

    @FXML private Button btnDelete; // THÊM DÒNG NÀY ĐỂ KẾT NỐI NÚT XÓA
    @FXML private Button btnEdit; // Nút sửa

    @FXML private TableView<Transaction> tableTransactions;
    private ObservableList<Transaction> transactionList;

    @FXML
    public void initialize() {
        cbType.getItems().addAll("Thu", "Chi");
        cbType.setPromptText("Chọn loại...");
        cbCategory.setPromptText("Chọn danh mục...");

        cbType.valueProperty().addListener((obs, oldVal, newVal) -> {
            cbCategory.getItems().clear();
            if ("Thu".equals(newVal)) {
                cbCategory.getItems().addAll("Lương", "Quà tặng", "Khác");
            } else if ("Chi".equals(newVal)) {
                cbCategory.getItems().addAll("Sức khỏe", "Giải trí", "Ăn uống", "Đi lại", "Giáo dục", "Khác");
            }
            cbCategory.getSelectionModel().clearSelection();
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
        colNote.setPrefWidth(120);

        tableTransactions.getColumns().clear();
        tableTransactions.getColumns().addAll(colDate, colCategory, colAmount, colWallet, colType, colNote);
    }

    private void loadTableData() {
        transactionList = FXCollections.observableArrayList(ExpenseManager.getInstance().getTransactions());
        tableTransactions.setItems(transactionList);
    }

    @FXML
    public void handleAddTransaction() {
        try {
            if (cbWallet.getValue() == null) throw new Exception("Vui lòng chọn Ví thanh toán!");
            if (cbType.getValue() == null) throw new Exception("Vui lòng chọn Loại giao dịch (Thu/Chi) trước!");
            if (cbCategory.getValue() == null) throw new Exception("Vui lòng chọn Danh mục giao dịch!");

            double amount = Double.parseDouble(txtAmount.getText());
            if (amount <= 0) throw new Exception("Số tiền phải lớn hơn 0!");

            String walletName = cbWallet.getValue();
            LocalDate date = dpDate.getValue();
            String typeStr = cbType.getValue();
            String category = cbCategory.getValue();
            String note = (tfNote != null && tfNote.getText() != null) ? tfNote.getText() : "";

            TransactionType type = typeStr.equals("Thu") ? TransactionType.INCOME : TransactionType.EXPENSE;
            boolean isExpense = (type == TransactionType.EXPENSE);

            Wallet selectedWallet = null;
            for (Wallet w : ExpenseManager.getInstance().getWallets()) {
                if (w.getName().equals(walletName)) {
                    selectedWallet = w;
                    break;
                }
            }
            if (selectedWallet == null) throw new Exception("Không tìm thấy dữ liệu ví này trong hệ thống!");

            double realCurrentBalance = selectedWallet.getBalance();
            Transaction newTransaction;
            String id = UUID.randomUUID().toString();

            if (type == TransactionType.INCOME) {
                newTransaction = new Income(id, amount, date, note, category, walletName, "Tiền mặt");
            } else {
                newTransaction = new Expense(id, amount, date, note, category, walletName, "Chuyển khoản");
            }

            ExpenseManager.getInstance().addTransaction(newTransaction, realCurrentBalance, isExpense);

            if (isExpense) {
                selectedWallet.withdraw(amount);
            } else {
                selectedWallet.deposit(amount);
            }

            transactionList.setAll(ExpenseManager.getInstance().getTransactions());
            tableTransactions.refresh();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Thành công");
            alert.setHeaderText(null);
            alert.setContentText("Giao dịch hoàn tất! Đã cập nhật số dư cho ví: " + walletName);
            alert.showAndWait();

            txtAmount.clear();
            if (tfNote != null) tfNote.clear();
            cbCategory.getSelectionModel().clearSelection();

        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Lỗi");
            alert.setContentText("Số tiền phải là số hợp lệ!");
            alert.showAndWait();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Lỗi");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    // =================================================================
    // --- BỔ SUNG LOGIC CHO ISSUE: HỘP THOẠI SỬA GIAO DỊCH (DIALOG) ---
    // =================================================================
    @FXML
    public void handleEditTransaction() {
        // 1. Lấy dữ liệu dòng đang được click chọn trên bảng
        Transaction selected = tableTransactions.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Cảnh báo");
            alert.setHeaderText(null);
            alert.setContentText("Vui lòng click chọn một giao dịch trong bảng trước khi bấm Sửa!");
            alert.showAndWait();
            return;
        }

        // 2. Tạo khung Hộp thoại (Dialog)
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Sửa Giao dịch");
        dialog.setHeaderText("Đang sửa giao dịch: " + selected.getCategory() + " (" + selected.getType() + ")");

        ButtonType saveBtn = new ButtonType("Lưu thay đổi", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        // 3. Xây dựng form nhập liệu (Đổ sẵn dữ liệu cũ vào form)
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        // Format số tiền để bỏ số .0 ở đuôi
        TextField editAmount = new TextField(String.format("%.0f", selected.getAmount()));
        DatePicker editDate = new DatePicker(selected.getDate());
        TextField editNote = new TextField(selected.getNote());
        editDate.setEditable(false);

        grid.add(new Label("Số tiền mới:"), 0, 0);
        grid.add(editAmount, 1, 0);
        grid.add(new Label("Ngày mới:"), 0, 1);
        grid.add(editDate, 1, 1);
        grid.add(new Label("Ghi chú mới:"), 0, 2);
        grid.add(editNote, 1, 2);

        dialog.getDialogPane().setContent(grid);

        // 4. Xử lý logic khi người dùng bấm "Lưu thay đổi"
        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == saveBtn) {
            try {
                double newAmount = Double.parseDouble(editAmount.getText());
                if (newAmount <= 0) throw new Exception("Số tiền mới phải lớn hơn 0!");

                // Truy xuất Ví tương ứng để kiểm tra và cập nhật số dư
                Wallet wallet = null;
                for (Wallet w : ExpenseManager.getInstance().getWallets()) {
                    if (w.getName().equals(selected.getWallet())) {
                        wallet = w;
                        break;
                    }
                }

                if (wallet == null) throw new Exception("Lỗi nghiêm trọng: Không tìm thấy ví của giao dịch này!");

                // THUẬT TOÁN BẢO VỆ VÍ: Trả lại tiền cũ -> Thử tiêu tiền mới
                if (selected.getType() == TransactionType.EXPENSE) {
                    wallet.deposit(selected.getAmount()); // Hoàn lại tiền chi cũ
                    try {
                        wallet.withdraw(newAmount); // Trừ tiền chi mới
                    } catch (Exception e) {
                        wallet.withdraw(selected.getAmount()); // Nếu quỹ không đủ, hoàn tác lại như cũ
                        throw e; // Ném lỗi ra ngoài cảnh báo
                    }
                } else {
                    wallet.withdraw(selected.getAmount()); // Rút lại tiền thu cũ
                    wallet.deposit(newAmount); // Cộng tiền thu mới
                }

                // Xóa giao dịch cũ
                ExpenseManager.getInstance().getTransactions().remove(selected);

                // Khởi tạo giao dịch mới với dữ liệu cập nhật (giữ nguyên ID cũ để bảo toàn lịch sử)
                Transaction newTransaction;
                if (selected.getType() == TransactionType.INCOME) {
                    newTransaction = new Income(selected.getId(), newAmount, editDate.getValue(), editNote.getText(), selected.getCategory(), selected.getWallet(), "Đã chỉnh sửa");
                } else {
                    newTransaction = new Expense(selected.getId(), newAmount, editDate.getValue(), editNote.getText(), selected.getCategory(), selected.getWallet(), "Đã chỉnh sửa");
                }

                ExpenseManager.getInstance().addTransaction(newTransaction, wallet.getBalance(), selected.getType() == TransactionType.EXPENSE);

                // Làm mới bảng hiển thị
                transactionList.setAll(ExpenseManager.getInstance().getTransactions());
                tableTransactions.refresh();

                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Thành công");
                successAlert.setHeaderText(null);
                successAlert.setContentText("Đã cập nhật giao dịch thành công!");
                successAlert.showAndWait();

            } catch (NumberFormatException e) {
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Lỗi");
                errorAlert.setContentText("Số tiền phải là số hợp lệ (Không chứa chữ)!");
                errorAlert.showAndWait();
            } catch (Exception e) {
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Lỗi Cập nhật");
                errorAlert.setContentText(e.getMessage());
                errorAlert.showAndWait();
            }
        }
    }
    // =================================================================
    // --- BỔ SUNG LOGIC CHO HỘP THOẠI XÓA GIAO DỊCH (CONFIRMATION) ---
    // =================================================================
    @FXML
    public void handleDeleteTransaction() {
        // 1. Lấy dữ liệu dòng đang được click chọn trên bảng
        Transaction selected = tableTransactions.getSelectionModel().getSelectedItem();

        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Cảnh báo");
            alert.setHeaderText(null);
            alert.setContentText("Vui lòng click chọn một giao dịch trong bảng trước khi bấm Xóa!");
            alert.showAndWait();
            return;
        }

        // 2. Hiện hộp thoại Xác nhận an toàn (Tránh trường hợp người dùng lỡ tay bấm nhầm)
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Xác nhận xóa");
        confirmAlert.setHeaderText("Bạn có chắc chắn muốn xóa giao dịch này?");

        // Định dạng số tiền để hiển thị trong thông báo cho đẹp
        String formattedAmount = String.format("%,.0f VND", selected.getAmount());
        confirmAlert.setContentText("Chi tiết: " + selected.getCategory() + " - " + formattedAmount);

        // 3. Xử lý logic nếu người dùng bấm "OK"
        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                // Truy xuất Ví tương ứng để hoàn tiền
                Wallet wallet = null;
                for (Wallet w : ExpenseManager.getInstance().getWallets()) {
                    if (w.getName().equals(selected.getWallet())) {
                        wallet = w;
                        break;
                    }
                }

                if (wallet == null) {
                    throw new Exception("Lỗi nghiêm trọng: Không tìm thấy ví của giao dịch này để hoàn tiền!");
                }

                // THUẬT TOÁN BẢO VỆ VÍ (HOÀN TIỀN)
                if (selected.getType() == TransactionType.EXPENSE) {
                    // Nếu đang xóa một khoản CHI -> Tiền chưa tiêu -> CỘNG lại vào ví
                    wallet.deposit(selected.getAmount());
                } else {
                    // Nếu đang xóa một khoản THU -> Tiền chưa kiếm được -> TRỪ khỏi ví
                    wallet.withdraw(selected.getAmount());
                }

                // 4. Xóa đối tượng khỏi bộ nhớ hệ thống
                ExpenseManager.getInstance().removeTransaction(selected);

                // 5. Làm mới lại bảng hiển thị
                transactionList.setAll(ExpenseManager.getInstance().getTransactions());
                tableTransactions.refresh();

                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Thành công");
                successAlert.setHeaderText(null);
                successAlert.setContentText("Đã xóa giao dịch và hoàn tất cập nhật lại số dư cho ví: " + wallet.getName());
                successAlert.showAndWait();

            } catch (Exception e) {
                // Ví dụ: Đang xóa khoản "Thu", hệ thống trừ tiền nhưng trong Ví lại đang cạn sạch tiền -> Báo lỗi ngay
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Lỗi Xóa Giao dịch");
                errorAlert.setContentText(e.getMessage());
                errorAlert.showAndWait();
            }
        }
    }
}