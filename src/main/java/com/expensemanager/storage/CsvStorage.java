package com.expensemanager.storage;

import com.expensemanager.model.Transaction;
import com.expensemanager.model.Income;
import com.expensemanager.model.Expense;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp CsvStorage chịu trách nhiệm lưu trữ và đọc dữ liệu giao dịch dưới định dạng CSV.
 */
public class CsvStorage implements Storage {

    // Khai báo hằng số cho tiêu đề cột để tái sử dụng nhiều lần.
    private static final String CSV_HEADER = "Type,ID,Amount,Date,Category,Wallet,Note,ExtraField";

    @Override
    public void save(List<Transaction> transactions, String path) {
        // Sử dụng try-with-resources để tự động đóng luồng ghi file sau khi hoàn thành.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            writer.write(CSV_HEADER);
            writer.newLine();

            for (Transaction transaction : transactions) {
                // Trích xuất trường dữ liệu đặc thù phụ thuộc vào lớp con tương ứng.
                String extraField = (transaction instanceof Income) ? ((Income) transaction).getSource() : ((Expense) transaction).getPaymentMethod();

                // Nối các thuộc tính lại với nhau bằng dấu phẩy để tạo thành một dòng chuẩn CSV.
                String line = String.join(",",
                        transaction.getType().toString(),
                        transaction.getId(),
                        String.valueOf(transaction.getAmount()),
                        transaction.getDate().toString(),
                        escapeCsv(transaction.getCategory()),
                        escapeCsv(transaction.getWallet()),
                        escapeCsv(transaction.getNote()),
                        escapeCsv(extraField)
                );

                writer.write(line);
                writer.newLine();
            }
            System.out.println("[Storage] Ghi file CSV thành công: " + path + ".");
        } catch (IOException e) {
            System.err.println("[Storage] Lỗi ghi file CSV: " + e.getMessage() + ".");
        }
    }

    @Override
    public List<Transaction> load(String path) {
        List<Transaction> transactionList = new ArrayList<>();
        File file = new File(path);

        // Nếu file dữ liệu chưa tồn tại, tiến hành tạo mới một file chứa sẵn hàng tiêu đề.
        if (!file.exists()) {
            System.out.println("[Storage] File " + path + " chưa tồn tại, đang khởi tạo file rỗng.");
            try {
                if (file.createNewFile()) {
                    try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                        writer.write(CSV_HEADER);
                        writer.newLine();
                    }
                }
            } catch (IOException e) {
                System.err.println("[Storage] Lỗi khởi tạo file rỗng: " + e.getMessage() + ".");
                return transactionList;
            }
            return transactionList;
        }

        // Tiến hành đọc dữ liệu từ file đã có sẵn trên máy.
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            // Đọc và bỏ qua dòng đầu tiên vì đó chỉ là tiêu đề.
            String line = reader.readLine();

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                // Cắt chuỗi dựa vào dấu phẩy, dùng -1 để giữ nguyên các mảng bị trống ở cuối.
                String[] data = line.split(",", -1);
                if (data.length < 8) {
                    continue;
                }

                try {
                    String typeString = data[0];
                    String id = data[1];
                    double amount = Double.parseDouble(data[2]);
                    LocalDate date = LocalDate.parse(data[3]);
                    String category = unescapeCsv(data[4]);
                    String wallet = unescapeCsv(data[5]);
                    String note = unescapeCsv(data[6]);
                    String extraField = unescapeCsv(data[7]);

                    // Khởi tạo đối tượng dựa trên loại giao dịch được ghi trong file.
                    if ("INCOME".equalsIgnoreCase(typeString)) {
                        transactionList.add(new Income(id, amount, date, note, category, wallet, extraField));
                    } else if ("EXPENSE".equalsIgnoreCase(typeString)) {
                        transactionList.add(new Expense(id, amount, date, note, category, wallet, extraField));
                    }
                } catch (Exception e) {
                    System.err.println("[Storage] Bỏ qua dòng lỗi do sai định dạng: " + line + ".");
                }
            }
            System.out.println("[Storage] Đọc dữ liệu từ file CSV thành công.");
        } catch (IOException e) {
            System.err.println("[Storage] Lỗi khi đọc file CSV: " + e.getMessage() + ".");
        }

        return transactionList;
    }

    // Hàm hỗ trợ mã hóa các dấu phẩy nội bộ để không phá hỏng cấu trúc cột của CSV.
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(",", "\\,");
    }

    // Hàm hỗ trợ giải mã trả lại dấu phẩy ban đầu khi nạp dữ liệu lên phần mềm.
    private String unescapeCsv(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\,", ",");
    }
}