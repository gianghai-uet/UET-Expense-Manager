package com.expensemanager.controller;

import com.expensemanager.model.SavingGoal;
import com.expensemanager.model.Wallet;
import com.expensemanager.service.ExpenseManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.UUID;

public class SavingGoalController {

    // Các biến kết nối với giao diện cho form Thêm Mục tiêu.
    @FXML private TextField nameTextField;
    @FXML private TextField targetAmountTextField;
    @FXML private DatePicker deadlineDatePicker;

    // Các biến kết nối với giao diện cho form Trích tiền.
    @FXML private ComboBox<String> goalComboBox;
    @FXML private ComboBox<String> walletComboBox;
    @FXML private TextField transferAmountTextField;

    @FXML private TableView<SavingGoal> goalsTableView;
    private ObservableList<SavingGoal> goalList;

    @FXML
    public void initialize() {
        // Đặt giá trị mặc định cho ngày hết hạn là 1 tháng sau kể từ hiện tại.
        deadlineDatePicker.setValue(LocalDate.now().plusMonths(1));

        // Khóa chức năng nhập tay để tránh việc người dùng nhập sai định dạng ngày tháng.
        deadlineDatePicker.setEditable(false);

        // Gọi hàm thiết lập các cột hiển thị cho bảng.
        setupTableColumns();

        // Gọi hàm tải dữ liệu lên bảng và các hộp chọn.
        loadData();
    }

    private void setupTableColumns() {
        // Khởi tạo cột hiển thị tên mục tiêu.
        TableColumn<SavingGoal, String> nameColumn = new TableColumn<>("Tên Mục tiêu");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameColumn.setPrefWidth(150);

        // Khởi tạo cột hiển thị số tiền mục tiêu cần đạt được.
        TableColumn<SavingGoal, String> targetColumn = new TableColumn<>("Mục tiêu");
        targetColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.format("%,.0f", cellData.getValue().getTargetAmount()))
        );
        targetColumn.setPrefWidth(120);

        // Khởi tạo cột hiển thị số tiền hiện tại đã tích lũy được.
        TableColumn<SavingGoal, String> currentColumn = new TableColumn<>("Đã gom được");
        currentColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.format("%,.0f", cellData.getValue().getCurrentAmount()))
        );
        currentColumn.setPrefWidth(120);

        // Khởi tạo cột hiển thị thanh tiến trình trực quan.
        TableColumn<SavingGoal, Double> progressColumn = new TableColumn<>("Tiến độ");
        progressColumn.setCellValueFactory(new PropertyValueFactory<>("progressPercentage"));
        progressColumn.setPrefWidth(150);

        // Tùy chỉnh cách hiển thị ô dữ liệu của cột tiến độ bằng ProgressBar.
        progressColumn.setCellFactory(column -> new TableCell<SavingGoal, Double>() {
            private final ProgressBar progressBar = new ProgressBar();
            private final VBox container = new VBox(progressBar);

            {
                // Thiết lập chiều rộng tối đa và căn giữa cho thanh tiến trình.
                progressBar.setMaxWidth(Double.MAX_VALUE);
                container.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Double progress, boolean empty) {
                super.updateItem(progress, empty);
                if (empty || progress == null) {
                    setGraphic(null);
                } else {
                    // Cập nhật giá trị cho thanh tiến trình dựa trên tỷ lệ từ 0.0 đến 1.0.
                    progressBar.setProgress(progress / 100.0);

                    // Đổi màu thanh tiến trình sang xanh lá nếu mục tiêu đã hoàn thành 100%.
                    if (progress >= 100.0) {
                        progressBar.setStyle("-fx-accent: #2ecc71;");
                    } else {
                        progressBar.setStyle("-fx-accent: #3498db;");
                    }
                    setGraphic(container);
                }
            }
        });

        // Xóa dữ liệu cột cũ và cập nhật danh sách cột mới vào bảng.
        goalsTableView.getColumns().clear();
        goalsTableView.getColumns().addAll(nameColumn, targetColumn, currentColumn, progressColumn);
    }

    private void loadData() {
        // Tải danh sách mục tiêu từ bộ nhớ trung tâm và đưa vào danh sách quan sát.
        goalList = FXCollections.observableArrayList(ExpenseManager.getInstance().getSavingGoals());
        goalsTableView.setItems(goalList);

        // Làm sạch danh sách hộp chọn mục tiêu trước khi nạp dữ liệu mới.
        goalComboBox.getItems().clear();
        for (SavingGoal goal : ExpenseManager.getInstance().getSavingGoals()) {
            // Chỉ nạp vào hộp chọn những mục tiêu chưa hoàn thành để tránh nạp thêm tiền thừa.
            if (!goal.isCompleted()) {
                goalComboBox.getItems().add(goal.getName());
            }
        }

        // Làm sạch và nạp danh sách các ví đang có trong hệ thống.
        walletComboBox.getItems().clear();
        for (Wallet wallet : ExpenseManager.getInstance().getWallets()) {
            walletComboBox.getItems().add(wallet.getName());
        }
    }

    @FXML
    public void handleAddGoal() {
        try {
            // Loại bỏ khoảng trắng thừa và kiểm tra tính hợp lệ của tên mục tiêu.
            String name = nameTextField.getText().trim();
            if (name.isEmpty()) {
                throw new IllegalArgumentException("Vui lòng nhập tên mục tiêu!");
            }

            // Lấy thông tin số tiền và ngày hết hạn từ giao diện.
            double targetAmount = Double.parseDouble(targetAmountTextField.getText());
            LocalDate deadline = deadlineDatePicker.getValue();

            // Kiểm tra xem người dùng đã chọn ngày hết hạn chưa.
            if (deadline == null) {
                throw new IllegalArgumentException("Vui lòng chọn ngày hết hạn!");
            }

            // Khởi tạo đối tượng mục tiêu tiết kiệm mới.
            SavingGoal newGoal = new SavingGoal(UUID.randomUUID().toString(), name, targetAmount, deadline);

            // Thêm mục tiêu vào hệ thống quản lý trung tâm.
            ExpenseManager.getInstance().addSavingGoal(newGoal);

            // Hiển thị thông báo thêm thành công.
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã thêm mục tiêu: " + name);

            // Làm sạch các ô nhập liệu để sẵn sàng cho lần sử dụng tiếp theo.
            nameTextField.clear();
            targetAmountTextField.clear();

            // Cập nhật lại giao diện bảng và các hộp chọn.
            loadData();

        } catch (NumberFormatException e) {
            // Xử lý lỗi khi người dùng nhập sai định dạng số tiền.
            showAlert(Alert.AlertType.ERROR, "Lỗi định dạng", "Số tiền phải là một số hợp lệ!");
        } catch (Exception e) {
            // Bắt và hiển thị các lỗi hệ thống khác.
            showAlert(Alert.AlertType.ERROR, "Lỗi hệ thống", e.getMessage());
        }
    }

    @FXML
    public void handleTransfer() {
        try {
            // Kiểm tra xem người dùng đã chọn đầy đủ mục tiêu và ví nguồn chưa.
            if (goalComboBox.getValue() == null) {
                throw new IllegalArgumentException("Vui lòng chọn Mục tiêu cần nạp tiền!");
            }
            if (walletComboBox.getValue() == null) {
                throw new IllegalArgumentException("Vui lòng chọn Ví nguồn!");
            }

            // Lấy số tiền cần trích từ ô nhập liệu.
            double transferAmount = Double.parseDouble(transferAmountTextField.getText());

            // Thực hiện trích tiền từ ví sang mục tiêu thông qua bộ xử lý trung tâm.
            ExpenseManager.getInstance().transferToSavingGoal(goalComboBox.getValue(), walletComboBox.getValue(), transferAmount);

            // Thông báo trích tiền và cập nhật thanh tiến trình thành công.
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Trích tiền thành công! Thanh tiến trình đã được cập nhật.");

            // Xóa nội dung ô nhập số tiền trích.
            transferAmountTextField.clear();

            // Làm mới bảng hiển thị và tải lại dữ liệu.
            goalsTableView.refresh();
            loadData();

        } catch (NumberFormatException e) {
            // Xử lý lỗi nếu số tiền trích không đúng định dạng.
            showAlert(Alert.AlertType.ERROR, "Lỗi định dạng", "Số tiền trích phải là số hợp lệ!");
        } catch (Exception e) {
            // Xử lý lỗi nghiệp vụ như không đủ tiền trong ví.
            showAlert(Alert.AlertType.ERROR, "Lỗi Trích tiền", e.getMessage());
        }
    }

    // Hàm tiện ích giúp khởi tạo và hiển thị hộp thoại thông báo nhằm giảm thiểu mã thừa.
    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}