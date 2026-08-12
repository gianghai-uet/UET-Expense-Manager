package com.expensemanager.controller;

import com.expensemanager.enums.TransactionType;
import com.expensemanager.model.Transaction;
import com.expensemanager.service.ExpenseManager;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class DashboardController {

    @FXML private PieChart categoryPieChart;
    @FXML private BarChart<String, Number> monthlyBarChart;

    @FXML private Label totalIncomeLabel;
    @FXML private Label totalExpenseLabel;
    @FXML private Label balanceLabel;

    @FXML private VBox topCategoriesVBox;
    @FXML private Label minExpenseLabel;

    @FXML
    public void initialize() {
        // Tải toàn bộ dữ liệu thống kê khi giao diện vừa khởi chạy.
        loadChartData();
    }

    private void loadChartData() {
        ExpenseManager manager = ExpenseManager.getInstance();

        // Gọi lần lượt các hàm xử lý chuyên biệt để code dễ đọc và dễ bảo trì hơn.
        updateSummaryCards(manager);
        updateCategoryPieChart(manager);
        updateMonthlyBarChart(manager);
        updateAdvancedStatistics(manager);
    }

    private void updateSummaryCards(ExpenseManager manager) {
        double totalIncome = 0;
        double totalExpense = 0;

        // Quét toàn bộ giao dịch để cộng dồn tổng thu và tổng chi.
        for (Transaction transaction : manager.getTransactions()) {
            if (transaction.getType() == TransactionType.INCOME) {
                totalIncome += transaction.getAmountInVND();
            } else if (transaction.getType() == TransactionType.EXPENSE) {
                totalExpense += transaction.getAmountInVND();
            }
        }

        // Định dạng số có dấu phẩy phân cách hàng nghìn và hiển thị lên các thẻ tổng quan.
        if (totalIncomeLabel != null) {
            totalIncomeLabel.setText(String.format("%,.0f VND", totalIncome));
        }
        if (totalExpenseLabel != null) {
            totalExpenseLabel.setText(String.format("%,.0f VND", totalExpense));
        }
        if (balanceLabel != null) {
            balanceLabel.setText(String.format("%,.0f VND", totalIncome - totalExpense));
        }
    }

    private void updateCategoryPieChart(ExpenseManager manager) {
        // Xóa dữ liệu cũ trên biểu đồ để tránh bị cộng dồn khi làm mới màn hình.
        categoryPieChart.getData().clear();

        // Lấy thống kê cơ cấu chi tiêu theo từng danh mục và vẽ thành các phần của biểu đồ tròn.
        Map<String, Double> categoryStats = manager.getStatisticsByCategory();
        for (Map.Entry<String, Double> entry : categoryStats.entrySet()) {
            categoryPieChart.getData().add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }
    }

    private void updateMonthlyBarChart(ExpenseManager manager) {
        // Làm sạch biểu đồ cột trước khi nạp dữ liệu mới.
        monthlyBarChart.getData().clear();

        // Khởi tạo và nạp dữ liệu cho chuỗi biểu đồ Tổng Thu.
        XYChart.Series<String, Number> incomeSeries = new XYChart.Series<>();
        incomeSeries.setName("Tổng thu");
        Map<String, Double> incomeMonthStats = manager.getTotalByMonth(TransactionType.INCOME);
        for (Map.Entry<String, Double> entry : incomeMonthStats.entrySet()) {
            incomeSeries.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        // Khởi tạo và nạp dữ liệu cho chuỗi biểu đồ Tổng Chi.
        XYChart.Series<String, Number> expenseSeries = new XYChart.Series<>();
        expenseSeries.setName("Tổng chi");
        Map<String, Double> expenseMonthStats = manager.getTotalByMonth(TransactionType.EXPENSE);
        for (Map.Entry<String, Double> entry : expenseMonthStats.entrySet()) {
            expenseSeries.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        // Gắn cả hai chuỗi dữ liệu vào biểu đồ cột để so sánh song song.
        monthlyBarChart.getData().addAll(incomeSeries, expenseSeries);
    }

    private void updateAdvancedStatistics(ExpenseManager manager) {
        // Xử lý hiển thị khoản chi nhỏ nhất với màu xanh lá cây tượng trưng cho sự tiết kiệm.
        Transaction minExpense = manager.getMinExpense();
        if (minExpense != null) {
            minExpenseLabel.setText(String.format("%,.0f VND\n", minExpense.getAmount()) + "(" + minExpense.getCategory() + ")");
            minExpenseLabel.setStyle("-fx-text-fill: #2ecc71;");
        } else {
            minExpenseLabel.setText("Chưa có dữ liệu");
            minExpenseLabel.setStyle("-fx-text-fill: #95a5a6;");
        }

        // Xử lý hiển thị bảng xếp hạng Top 3 danh mục tiêu tốn nhiều tiền nhất.
        if (topCategoriesVBox != null) {
            topCategoriesVBox.getChildren().clear();
            int currentRank = 1;

            for (Map.Entry<String, Double> entry : manager.getTopExpensiveCategories()) {
                if (currentRank > 3) {
                    break;
                }

                String medalIcon = "";
                String rankColor = "";

                // Gán biểu tượng huy chương và mã màu tương ứng cho từng thứ hạng.
                if (currentRank == 1) {
                    medalIcon = "🥇 ";
                    rankColor = "#F39C12";
                } else if (currentRank == 2) {
                    medalIcon = "🥈 ";
                    rankColor = "#7F8C8D";
                } else if (currentRank == 3) {
                    medalIcon = "🥉 ";
                    rankColor = "#D35400";
                }

                Label rankLabel = new Label(medalIcon + "Top " + currentRank + ": " + entry.getKey() + " - " + String.format("%,.0f VND", entry.getValue()));
                rankLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + rankColor + ";");

                topCategoriesVBox.getChildren().add(rankLabel);
                currentRank++;
            }

            // Hiển thị thông báo nếu người dùng chưa phát sinh bất kỳ khoản chi nào.
            if (currentRank == 1) {
                topCategoriesVBox.getChildren().add(new Label("Chưa có dữ liệu chi tiêu"));
            }
        }
    }

    @FXML
    public void handleExportExcel() {
        // Mở hộp thoại hệ thống để người dùng chọn vị trí lưu file báo cáo.
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Lưu báo cáo giao dịch (Excel)");
        fileChooser.setInitialFileName("BaoCaoChiTieu.xls");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel Files (*.xls)", "*.xls"));

        File saveFile = fileChooser.showSaveDialog(null);

        if (saveFile != null) {
            // Sử dụng khối try-with-resources để tự động đóng file sau khi ghi xong, tránh rò rỉ bộ nhớ.
            try (PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(new FileOutputStream(saveFile), StandardCharsets.UTF_8))) {

                // Khởi tạo cấu trúc bảng HTML để Excel có thể đọc và định dạng tự động.
                writer.println("<html><head><meta charset=\"UTF-8\"></head><body>");
                writer.println("<table border='1' style='border-collapse: collapse; font-family: Arial, sans-serif;'>");

                // Tạo dòng tiêu đề với nền xanh và chữ trắng nổi bật.
                writer.println("<tr style='background-color: #4318FF; color: white; font-weight: bold; text-align: center;'>");
                writer.println("<th style='padding: 10px;'>Ngày</th>");
                writer.println("<th style='padding: 10px;'>Danh mục</th>");
                writer.println("<th style='padding: 10px;'>Số tiền (VND)</th>");
                writer.println("<th style='padding: 10px;'>Nguồn tiền</th>");
                writer.println("<th style='padding: 10px;'>Loại</th>");
                writer.println("<th style='padding: 10px;'>Ghi chú</th>");
                writer.println("</tr>");

                // Quét qua danh sách giao dịch để đổ dữ liệu vào từng ô tương ứng.
                for (Transaction transaction : ExpenseManager.getInstance().getTransactions()) {
                    String formattedDate = transaction.getDate().toString();
                    String categoryName = transaction.getCategory();
                    String formattedAmount = String.format("%,.0f", transaction.getAmount());
                    String walletName = transaction.getWallet();
                    String transactionTypeStr = transaction.getType() == TransactionType.INCOME ? "Thu" : "Chi";
                    String transactionNote = transaction.getNote() != null ? transaction.getNote() : "";

                    // Tạo màu chữ phân biệt rõ ràng giữa khoản Thu (Xanh) và khoản Chi (Đỏ).
                    String typeColorCode = transaction.getType() == TransactionType.INCOME ? "#2ecc71" : "#e74c3c";

                    writer.println("<tr>");
                    writer.printf("<td style='padding: 5px; text-align: center;'>%s</td>", formattedDate);
                    writer.printf("<td style='padding: 5px;'>%s</td>", categoryName);
                    writer.printf("<td style='padding: 5px; font-weight: bold; text-align: right;'>%s</td>", formattedAmount);
                    writer.printf("<td style='padding: 5px;'>%s</td>", walletName);
                    writer.printf("<td style='padding: 5px; color: %s; font-weight: bold; text-align: center;'>%s</td>", typeColorCode, transactionTypeStr);
                    writer.printf("<td style='padding: 5px;'>%s</td>", transactionNote);
                    writer.println("</tr>");
                }

                // Đóng thẻ HTML để hoàn thiện file.
                writer.println("</table></body></html>");

                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã xuất báo cáo Excel thành công ra file:\n" + saveFile.getAbsolutePath());

            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi Xuất File", "Không thể xuất file: " + e.getMessage());
            }
        }
    }

    // Hàm tiện ích giúp hiển thị hộp thoại thông báo, áp dụng nguyên tắc DRY (Don't Repeat Yourself).
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}