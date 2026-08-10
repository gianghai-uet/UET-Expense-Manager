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

    @FXML private javafx.scene.layout.VBox vboxTopCategories;
    @FXML private Label lblMinExpense;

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

        // ==========================================================
        // 4. ĐỔ DỮ LIỆU THỐNG KÊ NÂNG CAO LÊN GIAO DIỆN
        // ==========================================================

        // A. Xử lý Khoản chi nhỏ nhất (Đổi sang màu Xanh lá cây)
        Transaction minExpense = manager.getMinExpense();
        if (minExpense != null) {
            lblMinExpense.setText(String.format("%,.0f VND\n", minExpense.getAmount())
                    + "(" + minExpense.getCategory() + ")");
            // Ép màu chữ thành xanh lá (Success Green)
            lblMinExpense.setStyle("-fx-text-fill: #2ecc71;");
        } else {
            lblMinExpense.setText("Chưa có dữ liệu");
            lblMinExpense.setStyle("-fx-text-fill: #95a5a6;"); // Màu xám nếu trống
        }

        // B. Xử lý Top Danh mục tốn kém (Thêm Huy chương và Màu sắc)
        if (vboxTopCategories != null) {
            vboxTopCategories.getChildren().clear(); // Xóa dữ liệu cũ
            int rank = 1;
            for (Map.Entry<String, Double> entry : manager.getTopExpensiveCategories()) {
                if (rank > 3) break; // Chỉ lấy Top 3

                String icon = "";
                String colorCode = "";

                // Gắn icon và mã màu tùy theo thứ hạng
                if (rank == 1) {
                    icon = "🥇 ";
                    colorCode = "#F39C12"; // Màu Vàng Gold
                } else if (rank == 2) {
                    icon = "🥈 ";
                    colorCode = "#7F8C8D"; // Màu Bạc Silver
                } else if (rank == 3) {
                    icon = "🥉 ";
                    colorCode = "#D35400"; // Màu Đồng Bronze
                }

                Label lbl = new Label(icon + "Top " + rank + ": " + entry.getKey() + " - " + String.format("%,.0f VND", entry.getValue()));

                // Định dạng phông chữ đậm và ép màu tương ứng
                lbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + colorCode + ";");

                vboxTopCategories.getChildren().add(lbl);
                rank++;
            }
            if (rank == 1) { // Nếu chưa có giao dịch nào
                vboxTopCategories.getChildren().add(new Label("Chưa có dữ liệu chi tiêu"));
            }
        }
    }

    // ==========================================================
    // --- NÂNG CẤP XUẤT BÁO CÁO EXCEL CHUẨN ĐẸP (CÓ MÀU SẮC) ---
    // ==========================================================
    @FXML
    public void handleExportExcel() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Lưu báo cáo giao dịch (Excel)");
        // Đổi đuôi mặc định sang .xls để Excel nhận diện cấu trúc
        fileChooser.setInitialFileName("BaoCaoChiTieu.xls");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Excel Files (*.xls)", "*.xls"));

        java.io.File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            try (java.io.PrintWriter writer = new java.io.PrintWriter(
                    new java.io.OutputStreamWriter(new java.io.FileOutputStream(file), java.nio.charset.StandardCharsets.UTF_8))) {

                // Sử dụng "Tuyệt chiêu" xuất HTML Table để Excel tự động chia cột và nhận diện màu sắc
                writer.println("<html><head><meta charset=\"UTF-8\"></head><body>");
                writer.println("<table border='1' style='border-collapse: collapse; font-family: Arial, sans-serif;'>");

                // Tiêu đề bảng: Đổ màu nền xanh tím giống giao diện, chữ trắng in đậm
                writer.println("<tr style='background-color: #4318FF; color: white; font-weight: bold; text-align: center;'>");
                writer.println("<th style='padding: 10px;'>Ngày</th>");
                writer.println("<th style='padding: 10px;'>Danh mục</th>");
                writer.println("<th style='padding: 10px;'>Số tiền (VND)</th>");
                writer.println("<th style='padding: 10px;'>Nguồn tiền</th>");
                writer.println("<th style='padding: 10px;'>Loại</th>");
                writer.println("<th style='padding: 10px;'>Ghi chú</th>");
                writer.println("</tr>");

                // Quét dữ liệu từ Bộ não và đổ vào từng ô (Cell)
                for (com.expensemanager.model.Transaction t : com.expensemanager.service.ExpenseManager.getInstance().getTransactions()) {
                    String date = t.getDate().toString();
                    String category = t.getCategory();

                    // Format số tiền có dấu phẩy phân cách hàng nghìn (VD: 1,221,000) cho dễ nhìn
                    String amount = String.format("%,.0f", t.getAmount());

                    String wallet = t.getWallet();
                    String type = t.getType() == com.expensemanager.enums.TransactionType.INCOME ? "Thu" : "Chi";
                    String note = t.getNote() != null ? t.getNote() : "";

                    // Tạo màu chữ Xanh/Đỏ cho cột Loại giống hệt giao diện
                    String typeColor = t.getType() == com.expensemanager.enums.TransactionType.INCOME ? "#2ecc71" : "#e74c3c";

                    // Ghi từng dòng dữ liệu
                    writer.println("<tr>");
                    writer.printf("<td style='padding: 5px; text-align: center;'>%s</td>", date);
                    writer.printf("<td style='padding: 5px;'>%s</td>", category);
                    writer.printf("<td style='padding: 5px; font-weight: bold; text-align: right;'>%s</td>", amount);
                    writer.printf("<td style='padding: 5px;'>%s</td>", wallet);
                    writer.printf("<td style='padding: 5px; color: %s; font-weight: bold; text-align: center;'>%s</td>", typeColor, type);
                    writer.printf("<td style='padding: 5px;'>%s</td>", note);
                    writer.println("</tr>");
                }

                writer.println("</table></body></html>");

                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
                alert.setTitle("Thành công");
                alert.setHeaderText(null);
                alert.setContentText("Đã xuất báo cáo Excel thành công ra file:\n" + file.getAbsolutePath());
                alert.showAndWait();

            } catch (Exception e) {
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
                alert.setTitle("Lỗi Xuất File");
                alert.setContentText("Không thể xuất file: " + e.getMessage());
                alert.showAndWait();
            }
        }
    }
}