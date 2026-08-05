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
}