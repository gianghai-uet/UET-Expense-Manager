package com.expensemanager.storage;

import com.expensemanager.model.Transaction;
import com.expensemanager.model.Income;
import com.expensemanager.model.Expense;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * CsvStorage triển khai interface Storage.
 */
public class CsvStorage implements Storage {

    private static final String CSV_HEADER = "Type,ID,Amount,Date,Category,Wallet,Note,ExtraField";

    @Override
    public void save(List<Transaction> transactions, String path) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            writer.write(CSV_HEADER);
            writer.newLine();

            for (Transaction t : transactions) {
                String extraField = (t instanceof Income) ? ((Income) t).getSource() : ((Expense) t).getPaymentMethod();
                String line = String.join(",",
                        t.getType().toString(),
                        t.getId(),
                        String.valueOf(t.getAmount()),
                        t.getDate().toString(),
                        escapeCsv(t.getCategory()),
                        escapeCsv(t.getWallet()),
                        escapeCsv(t.getNote()),
                        escapeCsv(extraField)
                );
                writer.write(line);
                writer.newLine();
            }
            System.out.println(" [Storage] Ghi file CSV thành công: " + path);
        } catch (IOException e) {
            System.err.println(" [Storage] Lỗi ghi file CSV: " + e.getMessage());
        }
    }

    @Override
    public List<Transaction> load(String path) {
        List<Transaction> list = new ArrayList<>();
        File file = new File(path);

        if (!file.exists()) {
            System.out.println(" [Storage] File " + path + " chưa tồn tại. Khởi tạo file rỗng");
            try {
                if (file.createNewFile()) {
                    try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                        writer.write(CSV_HEADER);
                        writer.newLine();
                    }
                }
            } catch (IOException e) {
                System.err.println(" [Storage] Lỗi khởi tạo file rỗng: " + e.getMessage());
                return list;
            }
            return list;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] data = line.split(",", -1);
                if (data.length < 8) continue;

                try {
                    String typeStr = data[0];
                    String id = data[1];
                    double amount = Double.parseDouble(data[2]);
                    LocalDate date = LocalDate.parse(data[3]);
                    String category = unescapeCsv(data[4]);
                    String wallet = unescapeCsv(data[5]);
                    String note = unescapeCsv(data[6]);
                    String extraField = unescapeCsv(data[7]);

                    if ("INCOME".equalsIgnoreCase(typeStr)) {
                        list.add(new Income(id, amount, date, note, category, wallet, extraField));
                    } else if ("EXPENSE".equalsIgnoreCase(typeStr)) {
                        list.add(new Expense(id, amount, date, note, category, wallet, extraField));
                    }
                } catch (Exception e) {
                    System.err.println(" [Storage] Bỏ qua dòng lỗi: " + line);
                }
            }
            System.out.println(" [Storage] Đọc dữ liệu từ file CSV thành công!");
        } catch (IOException e) {
            System.err.println(" [Storage] Lỗi khi đọc file CSV: " + e.getMessage());
        }
        return list;
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        return val.replace(",", "\\,");
    }

    private String unescapeCsv(String val) {
        if (val == null) return "";
        return val.replace("\\,", ",");
    }
}