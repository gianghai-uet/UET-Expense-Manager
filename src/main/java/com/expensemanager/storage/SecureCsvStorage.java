package com.expensemanager.storage;

import com.expensemanager.model.Transaction;
import com.expensemanager.model.Income;
import com.expensemanager.model.Expense;
import com.expensemanager.service.EncryptionService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.io.File;

/**
 * Lớp lưu trữ CSV có tích hợp mã hóa AES để bảo mật dữ liệu người dùng.
 */
public class SecureCsvStorage implements Storage {

    private static final String CSV_HEADER = "Type,ID,Amount,Date,Category,Wallet,Note,ExtraField";

    // Mật khẩu của User đang đăng nhập dùng làm chìa khóa mã hóa
    private final String password;
    private final EncryptionService encryptionService;

    /**
     * Khởi tạo SecureCsvStorage bắt buộc phải có mật khẩu để làm key giải mã.
     */
    public SecureCsvStorage(String password) {
        this.password = password;
        this.encryptionService = new EncryptionService();
    }

    @Override
    public void save(List<Transaction> transactions, String path) {
        StringBuilder csvContent = new StringBuilder();
        // Ghi dòng tiêu đề
        csvContent.append(CSV_HEADER).append("\n");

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
            csvContent.append(line).append("\n");
        }

        // Gọi hàm mã hóa toàn bộ chuỗi CSV và ghi ra file
        try {
            encryptionService.encryptToFile(csvContent.toString(), password, path);
            System.out.println(" [Secure Storage] Đã mã hóa và lưu file CSV an toàn: " + path);
        } catch (Exception e) {
            System.err.println(" [Secure Storage] Lỗi mã hóa khi ghi file: " + e.getMessage());
        }
    }

    @Override
    public List<Transaction> load(String path) {
        List<Transaction> list = new ArrayList<>();
        File file = new File(path);

        if (!file.exists()) {
            System.out.println(" [Secure Storage] File chưa tồn tại, trả về danh sách rỗng.");
            return list;
        }

        try {
            // Giải mã file thành chuỗi văn bản thuần túy
            String plainTextCsv = encryptionService.decryptFromFile(password, path);

            // Cắt chuỗi thành từng dòng
            String[] lines = plainTextCsv.split("\n");

            // Vòng lặp bỏ qua dòng đầu tiên (header)
            for (int i = 1; i < lines.length; i++) {
                String line = lines[i].trim();
                if (line.isEmpty()) continue;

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
                    System.err.println(" [Secure Storage] Bỏ qua dòng bị lỗi định dạng.");
                }
            }
            System.out.println(" [Secure Storage] Giải mã và đọc dữ liệu thành công!");
        } catch (Exception e) {
            System.err.println(" [Secure Storage] Lỗi giải mã! Có thể sai mật khẩu hoặc file bị hỏng: " + e.getMessage());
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