package com.expensemanager.controller;

import com.expensemanager.enums.TransactionType;
import com.expensemanager.model.Transaction;
import com.expensemanager.service.ExpenseManager;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

import java.util.Map;

public class DashboardController {

    @FXML private PieChart pieChartCategory;
    @FXML private BarChart<String, Number> barChartMonth;

    // --- KHAI BÁO 3 NHÃN (LABEL) ĐỂ NỐI VỚI FXML ---
    @FXML private Label lblTotalIncome;
    @FXML private Label lblTotalExpense;
    @FXML private Label lblBalance;

    @FXML
    public void initialize() {
        loadChartData();
    }

    private void loadChartData() {
        ExpenseManager manager = ExpenseManager.getInstance();

        // 1. TÍNH TOÁN VÀ CẬP NHẬT 3 THẺ TỔNG QUAN (THU, CHI, DƯ)
        double totalIncome = 0;
        double totalExpense = 0;

        for (Transaction t : manager.getTransactions()) {
            if (t.getType() == TransactionType.INCOME) {
                totalIncome += t.getAmountInVND();
            } else if (t.getType() == TransactionType.EXPENSE) {
                totalExpense += t.getAmountInVND();
            }
        }

        // Định dạng số có dấu phẩy (Ví dụ: 1,000,000) và đẩy lên giao diện
        if (lblTotalIncome != null) lblTotalIncome.setText(String.format("%,.0f VND", totalIncome));
        if (lblTotalExpense != null) lblTotalExpense.setText(String.format("%,.0f VND", totalExpense));
        if (lblBalance != null) lblBalance.setText(String.format("%,.0f VND", totalIncome - totalExpense));

        // 2. ĐỔ DỮ LIỆU BIỂU ĐỒ TRÒN (Chỉ thống kê Cơ cấu Chi tiêu)
        pieChartCategory.getData().clear(); // Xóa dữ liệu rác cũ (nếu có)
        Map<String, Double> categoryStats = manager.getStatisticsByCategory();
        for (Map.Entry<String, Double> entry : categoryStats.entrySet()) {
            pieChartCategory.getData().add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }

        // 3. ĐỔ DỮ LIỆU BIỂU ĐỒ CỘT (Hiển thị song song cả Thu và Chi)
        barChartMonth.getData().clear();

        // Cột Tổng Thu (Màu thứ 1)
        Map<String, Double> incomeMonthStats = manager.getTotalByMonth(TransactionType.INCOME);
        XYChart.Series<String, Number> seriesIncome = new XYChart.Series<>();
        seriesIncome.setName("Tổng thu");
        for (Map.Entry<String, Double> entry : incomeMonthStats.entrySet()) {
            seriesIncome.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        // Cột Tổng Chi (Màu thứ 2)
        Map<String, Double> expenseMonthStats = manager.getTotalByMonth(TransactionType.EXPENSE);
        XYChart.Series<String, Number> seriesExpense = new XYChart.Series<>();
        seriesExpense.setName("Tổng chi");
        for (Map.Entry<String, Double> entry : expenseMonthStats.entrySet()) {
            seriesExpense.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        // Đẩy cả 2 nhóm dữ liệu vào biểu đồ
        barChartMonth.getData().addAll(seriesIncome, seriesExpense);
    }
    // ==========================================================
    // --- BỔ SUNG LOGIC XUẤT BÁO CÁO RA FILE EXCEL (CSV)     ---
    // ==========================================================
    @FXML
    public void handleExportExcel() {
        // 1. Mở cửa sổ cho người dùng chọn nơi lưu file
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Lưu báo cáo giao dịch (Excel/CSV)");
        fileChooser.setInitialFileName("BaoCaoChiTieu.csv");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Excel / CSV Files (*.csv)", "*.csv"));

        java.io.File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            // 2. Thuật toán ghi file với định dạng UTF-8 BOM để Excel không bị lỗi tiếng Việt
            try (java.io.PrintWriter writer = new java.io.PrintWriter(
                    new java.io.OutputStreamWriter(new java.io.FileOutputStream(file), java.nio.charset.StandardCharsets.UTF_8))) {

                // Ký tự BOM (Byte Order Mark) báo cho Excel biết đây là file UTF-8
                writer.write('\ufeff');

                // Ghi dòng Tiêu đề (Header) của bảng
                writer.println("Ngày,Danh mục,Số tiền (VND),Nguồn tiền,Loại,Ghi chú");

                // Lấy toàn bộ dữ liệu giao dịch từ hệ thống và ghi từng dòng
                for (com.expensemanager.model.Transaction t : com.expensemanager.service.ExpenseManager.getInstance().getTransactions()) {
                    String date = t.getDate().toString();
                    String category = escapeCSV(t.getCategory());

                    // Format số tiền không có dấu phẩy thập phân để Excel dễ cộng trừ
                    String amount = String.format("%.0f", t.getAmount());

                    String wallet = escapeCSV(t.getWallet());
                    String type = t.getType() == com.expensemanager.enums.TransactionType.INCOME ? "Thu" : "Chi";
                    String note = escapeCSV(t.getNote());

                    // Nối các cột bằng dấu phẩy và xuống dòng
                    writer.printf("%s,%s,%s,%s,%s,%s\n", date, category, amount, wallet, type, note);
                }

                // Thông báo thành công
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
                alert.setTitle("Thành công");
                alert.setHeaderText(null);
                alert.setContentText("Đã xuất báo cáo thành công ra file:\n" + file.getAbsolutePath());
                alert.showAndWait();

            } catch (Exception e) {
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
                alert.setTitle("Lỗi Xuất File");
                alert.setContentText("Không thể xuất file: " + e.getMessage());
                alert.showAndWait();
            }
        }
    }

    /**
     * Hàm phụ trợ: Tránh lỗi khi trong Ghi chú người dùng có gõ dấu phẩy (,) làm vỡ cột của Excel
     */
    private String escapeCSV(String data) {
        if (data == null) return "";
        // Nếu chuỗi chứa dấu phẩy, dấu nháy kép hoặc xuống dòng, phải bọc nó trong dấu nháy kép
        if (data.contains(",") || data.contains("\"") || data.contains("\n")) {
            data = data.replace("\"", "\"\"");
            return "\"" + data + "\"";
        }
        return data;
    }
}