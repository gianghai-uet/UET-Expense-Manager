package com.expensemanager.controller;

import com.expensemanager.enums.Period;
import com.expensemanager.enums.TransactionType;
import com.expensemanager.model.Category;
import com.expensemanager.model.Expense;
import com.expensemanager.model.Income;
import com.expensemanager.model.RecurringExpense;
import com.expensemanager.model.Transaction;
import com.expensemanager.model.Wallet;
import com.expensemanager.service.ExchangeRateService;
import com.expensemanager.service.ExpenseManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class TransactionController {

    @FXML private TextField searchTextField;
    @FXML private TextField amountTextField;
    @FXML private ComboBox<String> currencyComboBox;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<String> walletComboBox;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private TextField noteTextField;
    @FXML private CheckBox recurringCheckBox;

    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    @FXML private TableView<Transaction> transactionsTableView;

    private ObservableList<Transaction> transactionList;

    @FXML
    public void initialize() {
        // Khởi tạo danh sách các loại tiền tệ được hệ thống hỗ trợ.
        if (currencyComboBox != null) {
            currencyComboBox.getItems().addAll("VND", "USD", "EUR", "JPY", "KRW");
            currencyComboBox.getSelectionModel().selectFirst();
        }

        // Thiết lập các lựa chọn cơ bản cho hộp chọn loại giao dịch.
        typeComboBox.getItems().addAll("Thu", "Chi");
        typeComboBox.setPromptText("Chọn loại...");
        categoryComboBox.setPromptText("Chọn danh mục...");

        // Ẩn hộp kiểm định kỳ theo mặc định, nó chỉ được hiện ra khi người dùng chọn loại giao dịch là Chi.
        if (recurringCheckBox != null) {
            recurringCheckBox.setVisible(false);
        }

        // Lắng nghe sự thay đổi của loại giao dịch để lọc lại danh sách danh mục cho phù hợp.
        typeComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            categoryComboBox.getItems().clear();
            TransactionType typeToFilter = "Thu".equals(newValue) ? TransactionType.INCOME : TransactionType.EXPENSE;

            for (Category category : ExpenseManager.getInstance().getCategories()) {
                if (category.getType() == typeToFilter) {
                    categoryComboBox.getItems().add(category.getName());
                }
            }
            categoryComboBox.getSelectionModel().clearSelection();

            // Cập nhật trạng thái hiển thị của hộp kiểm định kỳ dựa trên loại giao dịch mới.
            if (recurringCheckBox != null) {
                if ("Chi".equals(newValue)) {
                    recurringCheckBox.setVisible(true);
                } else {
                    recurringCheckBox.setVisible(false);
                    recurringCheckBox.setSelected(false);
                }
            }
        });

        // Thiết lập ngày mặc định là ngày hôm nay và khóa chức năng nhập tay để tránh lỗi định dạng.
        datePicker.setValue(LocalDate.now());
        datePicker.setEditable(false);

        // Nạp danh sách các ví đang có trong hệ thống vào hộp chọn.
        walletComboBox.getItems().clear();
        for (Wallet wallet : ExpenseManager.getInstance().getWallets()) {
            walletComboBox.getItems().add(wallet.getName());
        }
        if (!walletComboBox.getItems().isEmpty()) {
            walletComboBox.getSelectionModel().selectFirst();
        }

        // Thiết lập bộ lọc chống spam, tự động chặn nếu người dùng nhập ghi chú dài hơn 100 ký tự.
        if (noteTextField != null) {
            noteTextField.textProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue != null && newValue.length() > 100) {
                    noteTextField.setText(oldValue);
                }
            });
        }

        // Khởi tạo các cột cho bảng và nạp dữ liệu ban đầu.
        setupTableColumns();
        loadTableData();
    }

    private void setupTableColumns() {
        // Cột hiển thị ngày tháng diễn ra giao dịch.
        TableColumn<Transaction, LocalDate> dateColumn = new TableColumn<>("Ngày");
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateColumn.setPrefWidth(90);

        // Cột hiển thị tên danh mục của giao dịch.
        TableColumn<Transaction, String> categoryColumn = new TableColumn<>("Danh mục");
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        categoryColumn.setPrefWidth(100);

        // Cột hiển thị số tiền, đi kèm với logic định dạng chữ thông minh.
        TableColumn<Transaction, Double> amountColumn = new TableColumn<>("Số tiền (VND)");
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountColumn.setPrefWidth(120);

        // Tùy chỉnh cách hiển thị số tiền để thân thiện với người đọc (Thêm chữ Tỷ, Triệu, Nghìn).
        amountColumn.setCellFactory(column -> new TableCell<Transaction, Double>() {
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

        // Cột hiển thị tên ví hoặc nguồn tiền được sử dụng.
        TableColumn<Transaction, String> walletColumn = new TableColumn<>("Nguồn tiền");
        walletColumn.setCellValueFactory(new PropertyValueFactory<>("wallet"));
        walletColumn.setPrefWidth(100);

        // Cột hiển thị phân loại giao dịch là Thu hay Chi.
        TableColumn<Transaction, TransactionType> typeColumn = new TableColumn<>("Loại");
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeColumn.setPrefWidth(80);

        // Cột hiển thị thông tin ghi chú chi tiết.
        TableColumn<Transaction, String> noteColumn = new TableColumn<>("Ghi chú");
        noteColumn.setCellValueFactory(new PropertyValueFactory<>("note"));
        noteColumn.setPrefWidth(200);

        // Xóa các cột cũ và áp dụng cấu trúc cột mới vào bảng giao dịch.
        transactionsTableView.getColumns().clear();
        transactionsTableView.getColumns().addAll(dateColumn, categoryColumn, amountColumn, walletColumn, typeColumn, noteColumn);
    }

    private void loadTableData() {
        // Lấy dữ liệu từ bộ não trung tâm và bọc nó vào một danh sách có khả năng lọc.
        transactionList = FXCollections.observableArrayList(ExpenseManager.getInstance().getTransactions());
        FilteredList<Transaction> filteredData = new FilteredList<>(transactionList, predicate -> true);

        // Lắng nghe thanh tìm kiếm để lọc dữ liệu theo thời gian thực (Real-time search).
        if (searchTextField != null) {
            searchTextField.textProperty().addListener((observable, oldValue, newValue) -> {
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

        // Bọc dữ liệu đã lọc vào một danh sách có khả năng sắp xếp và liên kết với bảng.
        SortedList<Transaction> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(transactionsTableView.comparatorProperty());
        transactionsTableView.setItems(sortedData);
    }

    @FXML
    public void handleAddTransaction() {
        try {
            // Kiểm tra các trường dữ liệu bắt buộc trước khi tiến hành xử lý.
            if (walletComboBox.getValue() == null) throw new IllegalArgumentException("Vui lòng chọn Ví thanh toán!");
            if (typeComboBox.getValue() == null) throw new IllegalArgumentException("Vui lòng chọn Loại giao dịch (Thu/Chi) trước!");
            if (categoryComboBox.getValue() == null) throw new IllegalArgumentException("Vui lòng chọn Danh mục giao dịch!");

            // Lấy số tiền người dùng nhập và kiểm tra tính hợp lệ.
            double originalAmount = Double.parseDouble(amountTextField.getText());
            if (originalAmount <= 0) throw new IllegalArgumentException("Số tiền phải lớn hơn 0!");

            String currency = currencyComboBox.getValue();

            // Nếu là tiền Việt thì lưu trực tiếp, nếu là ngoại tệ thì tiến hành gọi API quy đổi ngầm.
            if ("VND".equals(currency)) {
                executeSaveTransaction(originalAmount, originalAmount, currency, 1.0);
            } else {
                // Tạm thời vô hiệu hóa nút bấm để tránh người dùng click nhiều lần gây lỗi mạng.
                addButton.setDisable(true);
                addButton.setText("Đang quy đổi...");

                // Đẩy tác vụ gọi API mạng sang một luồng chạy nền (Background Thread).
                CompletableFuture.supplyAsync(() -> {
                            return ExchangeRateService.convertToVND(originalAmount, currency);
                        }).thenAcceptAsync(finalAmountInVND -> {
                            // Tính toán tỷ giá thực tế và thực hiện lưu dữ liệu trên luồng giao diện chính.
                            double exchangeRate = finalAmountInVND / originalAmount;
                            executeSaveTransaction(finalAmountInVND, originalAmount, currency, exchangeRate);

                            // Khôi phục lại trạng thái ban đầu của nút bấm.
                            addButton.setDisable(false);
                            addButton.setText("[ Thêm ]");
                        }, Platform::runLater)
                        .exceptionally(exception -> {
                            // Xử lý lỗi nếu mạng có vấn đề hoặc API không phản hồi.
                            Platform.runLater(() -> {
                                showAlert(Alert.AlertType.ERROR, "Lỗi hệ thống", "Có lỗi xảy ra: " + exception.getMessage());
                                addButton.setDisable(false);
                                addButton.setText("[ Thêm ]");
                            });
                            return null;
                        });
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi định dạng", "Số tiền phải là số hợp lệ!");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi nghiệp vụ", e.getMessage());
        }
    }

    private void executeSaveTransaction(double amountInVND, double originalAmount, String currency, double exchangeRate) {
        try {
            // Lấy các thông tin còn lại từ giao diện người dùng.
            String walletName = walletComboBox.getValue();
            LocalDate transactionDate = datePicker.getValue();
            String typeString = typeComboBox.getValue();
            String category = categoryComboBox.getValue();
            String noteInput = (noteTextField != null && noteTextField.getText() != null) ? noteTextField.getText() : "";

            // Ghi chú thêm thông tin tỷ giá nếu giao dịch sử dụng ngoại tệ.
            String finalNote = noteInput;
            if (!"VND".equals(currency)) {
                String rateInfo = String.format(" (Gốc: %.2f %s - Tỷ giá: %,.0f)", originalAmount, currency, exchangeRate);
                finalNote += rateInfo;
            }

            // Xác định loại giao dịch dựa trên chuỗi văn bản.
            TransactionType type = typeString.equals("Thu") ? TransactionType.INCOME : TransactionType.EXPENSE;
            boolean isExpense = (type == TransactionType.EXPENSE);

            // Tìm kiếm đối tượng ví tương ứng trong hệ thống.
            Wallet selectedWallet = null;
            for (Wallet wallet : ExpenseManager.getInstance().getWallets()) {
                if (wallet.getName().equals(walletName)) {
                    selectedWallet = wallet;
                    break;
                }
            }
            if (selectedWallet == null) throw new IllegalStateException("Không tìm thấy dữ liệu ví!");

            double currentWalletBalance = selectedWallet.getBalance();
            Transaction newTransaction;
            String uniqueId = UUID.randomUUID().toString();

            // Áp dụng Đa hình: Dựa vào lựa chọn của người dùng để khởi tạo đúng lớp đối tượng con.
            if (type == TransactionType.INCOME) {
                newTransaction = new Income(uniqueId, amountInVND, transactionDate, finalNote, category, walletName, "Tiền mặt");
            } else {
                if (recurringCheckBox != null && recurringCheckBox.isSelected()) {
                    // Nếu là khoản chi định kỳ, gắn thêm nhãn và khởi tạo đối tượng RecurringExpense.
                    finalNote += " [🔄 Định kỳ Hằng tháng]";
                    newTransaction = new RecurringExpense(uniqueId, amountInVND, transactionDate, finalNote, category, walletName, "Chuyển khoản", Period.MONTHLY);
                } else {
                    // Khởi tạo đối tượng chi tiêu thông thường.
                    newTransaction = new Expense(uniqueId, amountInVND, transactionDate, finalNote, category, walletName, "Chuyển khoản");
                }
            }

            // Lưu giao dịch vào bộ não trung tâm và cập nhật số dư cho ví.
            ExpenseManager.getInstance().addTransaction(newTransaction, currentWalletBalance, isExpense);

            if (isExpense) {
                selectedWallet.withdraw(amountInVND);
            } else {
                selectedWallet.deposit(amountInVND);
            }

            // Làm mới giao diện bảng để hiển thị dữ liệu mới nhất.
            transactionList.setAll(ExpenseManager.getInstance().getTransactions());
            transactionsTableView.refresh();

            // Thông báo lưu giao dịch thành công.
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Giao dịch hoàn tất! Đã cập nhật số dư cho ví: " + walletName);

            // Xóa trắng các trường nhập liệu để chuẩn bị cho giao dịch tiếp theo.
            amountTextField.clear();
            if (noteTextField != null) noteTextField.clear();
            categoryComboBox.getSelectionModel().clearSelection();
            if (recurringCheckBox != null) recurringCheckBox.setSelected(false);

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi xử lý", e.getMessage());
        }
    }

    @FXML
    public void handleEditTransaction() {
        // Lấy ra giao dịch đang được chọn trong bảng.
        Transaction selectedTransaction = transactionsTableView.getSelectionModel().getSelectedItem();
        if (selectedTransaction == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng click chọn một giao dịch trong bảng trước khi bấm Sửa!");
            return;
        }

        // Tạo một hộp thoại tùy chỉnh để cho phép người dùng nhập thông tin chỉnh sửa.
        Dialog<ButtonType> editDialog = new Dialog<>();
        editDialog.setTitle("Sửa Giao dịch");
        editDialog.setHeaderText("Đang sửa giao dịch: " + selectedTransaction.getCategory() + " (" + selectedTransaction.getType() + ")");
        ButtonType saveBtnType = new ButtonType("Lưu thay đổi", ButtonBar.ButtonData.OK_DONE);
        editDialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        // Khởi tạo lưới giao diện bên trong hộp thoại.
        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(20, 150, 10, 10));

        TextField editAmountTextField = new TextField(String.format("%.0f", selectedTransaction.getAmount()));
        DatePicker editDatePicker = new DatePicker(selectedTransaction.getDate());
        TextField editNoteTextField = new TextField(selectedTransaction.getNote());

        // Áp dụng bộ lọc chống spam cho trường ghi chú bên trong hộp thoại sửa.
        editNoteTextField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.length() > 100) {
                editNoteTextField.setText(oldValue);
            }
        });

        editDatePicker.setEditable(false);

        // Gắn các trường nhập liệu vào lưới giao diện.
        gridPane.add(new Label("Số tiền mới (VND):"), 0, 0);
        gridPane.add(editAmountTextField, 1, 0);
        gridPane.add(new Label("Ngày mới:"), 0, 1);
        gridPane.add(editDatePicker, 1, 1);
        gridPane.add(new Label("Ghi chú mới:"), 0, 2);
        gridPane.add(editNoteTextField, 1, 2);
        editDialog.getDialogPane().setContent(gridPane);

        // Hiển thị hộp thoại và chờ phản hồi từ người dùng.
        Optional<ButtonType> result = editDialog.showAndWait();
        if (result.isPresent() && result.get() == saveBtnType) {
            try {
                // Kiểm tra tính hợp lệ của số tiền mới vừa nhập.
                double newAmount = Double.parseDouble(editAmountTextField.getText());
                if (newAmount <= 0) throw new IllegalArgumentException("Số tiền mới phải lớn hơn 0!");

                // Tìm lại ví cũ để thực hiện việc hoàn trả và trừ lại tiền.
                Wallet wallet = null;
                for (Wallet w : ExpenseManager.getInstance().getWallets()) {
                    if (w.getName().equals(selectedTransaction.getWallet())) {
                        wallet = w;
                        break;
                    }
                }
                if (wallet == null) throw new IllegalStateException("Lỗi nghiêm trọng: Không tìm thấy ví!");

                // Cập nhật lại số dư ví một cách an toàn.
                if (selectedTransaction.getType() == TransactionType.EXPENSE) {
                    wallet.deposit(selectedTransaction.getAmount());
                    try {
                        wallet.withdraw(newAmount);
                    } catch (Exception e) {
                        wallet.withdraw(selectedTransaction.getAmount());
                        throw e;
                    }
                } else {
                    wallet.withdraw(selectedTransaction.getAmount());
                    wallet.deposit(newAmount);
                }

                // Gỡ bỏ giao dịch cũ khỏi hệ thống để thay thế bằng giao dịch mới.
                ExpenseManager.getInstance().getTransactions().remove(selectedTransaction);
                Transaction updatedTransaction;

                // Khởi tạo lại giao dịch mới với các thông tin đã được chỉnh sửa, giữ nguyên kiểu đối tượng.
                if (selectedTransaction.getType() == TransactionType.INCOME) {
                    updatedTransaction = new Income(selectedTransaction.getId(), newAmount, editDatePicker.getValue(), editNoteTextField.getText(), selectedTransaction.getCategory(), selectedTransaction.getWallet(), "Đã chỉnh sửa");
                } else {
                    if (selectedTransaction instanceof RecurringExpense) {
                        updatedTransaction = new RecurringExpense(selectedTransaction.getId(), newAmount, editDatePicker.getValue(), editNoteTextField.getText(), selectedTransaction.getCategory(), selectedTransaction.getWallet(), "Đã chỉnh sửa", Period.MONTHLY);
                    } else {
                        updatedTransaction = new Expense(selectedTransaction.getId(), newAmount, editDatePicker.getValue(), editNoteTextField.getText(), selectedTransaction.getCategory(), selectedTransaction.getWallet(), "Đã chỉnh sửa");
                    }
                }

                // Đưa giao dịch đã chỉnh sửa vào hệ thống.
                ExpenseManager.getInstance().addTransaction(updatedTransaction, wallet.getBalance(), selectedTransaction.getType() == TransactionType.EXPENSE);

                // Đồng bộ lại dữ liệu lên bảng hiển thị.
                transactionList.setAll(ExpenseManager.getInstance().getTransactions());
                transactionsTableView.refresh();

                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã cập nhật giao dịch thành công!");

            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi định dạng", "Số tiền phải là số hợp lệ (Không chứa chữ)!");
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi Cập nhật", e.getMessage());
            }
        }
    }

    @FXML
    public void handleDeleteTransaction() {
        // Kiểm tra xem người dùng đã chọn giao dịch cần xóa chưa.
        Transaction selectedTransaction = transactionsTableView.getSelectionModel().getSelectedItem();
        if (selectedTransaction == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng click chọn một giao dịch trong bảng trước khi bấm Xóa!");
            return;
        }

        // Tạo hộp thoại xác nhận để tránh việc người dùng bấm nhầm gây mất dữ liệu.
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Xác nhận xóa");
        confirmAlert.setHeaderText("Bạn có chắc chắn muốn xóa giao dịch này?");
        confirmAlert.setContentText("Chi tiết: " + selectedTransaction.getCategory() + " - " + String.format("%,.0f VND", selectedTransaction.getAmount()));

        // Chờ xác nhận từ người dùng.
        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                // Hoàn lại số tiền của giao dịch bị xóa vào ví tương ứng.
                Wallet wallet = null;
                for (Wallet w : ExpenseManager.getInstance().getWallets()) {
                    if (w.getName().equals(selectedTransaction.getWallet())) {
                        wallet = w;
                        break;
                    }
                }
                if (wallet == null) throw new IllegalStateException("Không tìm thấy ví để hoàn tiền!");

                if (selectedTransaction.getType() == TransactionType.EXPENSE) {
                    wallet.deposit(selectedTransaction.getAmount());
                } else {
                    wallet.withdraw(selectedTransaction.getAmount());
                }

                // Xóa giao dịch khỏi bộ nhớ trung tâm.
                ExpenseManager.getInstance().removeTransaction(selectedTransaction);

                // Cập nhật lại giao diện bảng.
                transactionList.setAll(ExpenseManager.getInstance().getTransactions());
                transactionsTableView.refresh();

                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã xóa giao dịch và hoàn tất cập nhật lại số dư ví!");

            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi Xóa Giao dịch", e.getMessage());
            }
        }
    }

    // Hàm tiện ích hỗ trợ hiển thị hộp thoại cảnh báo cho người dùng.
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}