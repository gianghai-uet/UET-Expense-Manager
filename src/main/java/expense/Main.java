package expense;
import expense.model.Transaction;
import expense.model.Income;
import expense.model.Expense;
import expense.storage.CsvStorage;
import expense.storage.Storage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main (String[] args) {
        String filePath = "transactions.csv";
        Storage storage = new CsvStorage();

        System.out.println("Khởi tạo danh sách giao dịch ảo");
        List<Transaction> mockData = new ArrayList<>();
        mockData.add(new Income("T001", 12000000, LocalDate.of(2026,7,10), "Luong thuc tap", "Luong", "Vietcombank", "UET VNU"));
        mockData.add(new Expense("T002", 450000, LocalDate.of(2026,7,12), "Di an lau", "An uong", "Momo", "Chuyen khoan QR"));
        mockData.add(new Expense("T003", 85000, LocalDate.of(2026,7,13), "Vot cau long", "The thao", "Tien mat", "Tien mat truc tiep"));
        System.out.println("Danh sách mock data sắp lưu:");
        for (Transaction transaction : mockData) {
            System.out.println(transaction);
        }
        System.out.println("Ghi danh sách ra file CSV");
        storage.save(mockData, filePath);
        System.out.println("Đọc dữ liệu từ file CSV đã ghi");
        List<Transaction> loadedData = storage.load(filePath);
        System.out.println("In dữ liệu ra console");
        for (Transaction transaction : loadedData) {
            if (transaction instanceof Income) {
                Income income = (Income) transaction;
                System.out.println("[THU NHẬP] Nguồn: " + income.getSource() + " | Chi tiết: " + income);
            } else if (transaction instanceof Expense) {
                Expense expense = (Expense) transaction;
                System.out.println("[CHI TIÊU] Phương thức thanh toán: " + expense.getPaymentMethod() + " | Chi tiết: " + expense);
            }
        }
        System.out.println("\n>>> HOÀN THÀNH");
    }
}