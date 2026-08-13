package com.expensemanager.storage;

import com.expensemanager.model.Expense;
import com.expensemanager.model.Income;
import com.expensemanager.model.Transaction;
import com.expensemanager.service.EncryptionService;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp lưu trữ CSV có tích hợp mã hóa AES để bảo vệ sự riêng tư của dữ liệu người dùng.
 */
public class SecureCsvStorage implements Storage {

    // Khai báo hằng số cho tiêu đề cột trong file CSV.
    private static final String CSV_HEADER = "Type,ID,Amount,Date,Category,Wallet,Note,ExtraField";

    private final String password;
    private final EncryptionService encryptionService;

    public SecureCsvStorage(String password) {
        // Khóa chặt việc tạo ra đối tượng nếu không có chìa khóa bảo mật hợp lệ.
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu dùng làm chìa khóa mã hóa không được để trống.");
        }

        this.password = password;
        this.encryptionService = new EncryptionService();
    }

    @Override
    public void save(List<Transaction> transactions, String path) {
        StringBuilder csvContent = new StringBuilder();

        // Ghi dòng tiêu đề vào đầu file CSV cùng với ký tự ngắt dòng tương thích đa nền tảng.
        csvContent.append(CSV_HEADER).append(System.lineSeparator());

        for (Transaction transaction : transactions) {
            // Xác định trường dữ liệu bổ sung dựa theo loại lớp con là khoản Thu hay Chi.
            String extraField = (transaction instanceof Income) ? ((Income) transaction).getSource() : ((Expense) transaction).getPaymentMethod();

            // Ráp nối các thuộc tính lại với nhau bằng dấu phẩy theo chuẩn file CSV.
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
            csvContent.append(line).append(System.lineSeparator());
        }

        // Kích hoạt dịch vụ mã hóa để khóa toàn bộ chuỗi văn bản trước khi xuất ra ổ cứng.
        try {
            encryptionService.encryptToFile(csvContent.toString(), password, path);
            System.out.println("[Secure Storage] Đã mã hóa và lưu file CSV an toàn: " + path + ".");
        } catch (Exception e) {
            System.err.println("[Secure Storage] Lỗi mã hóa khi ghi file: " + e.getMessage() + ".");
        }
    }

    @Override
    public List<Transaction> load(String path) {
        List<Transaction> transactionList = new ArrayList<>();
        File file = new File(path);

        // Báo cáo và trả về một danh sách rỗng nếu đường dẫn không chứa dữ liệu.
        if (!file.exists()) {
            System.out.println("[Secure Storage] File chưa tồn tại, trả về danh sách rỗng.");
            return transactionList;
        }

        try {
            // Yêu cầu bộ mã hóa dịch ngược nội dung file thành văn bản có thể đọc được.
            String plainTextCsv = encryptionService.decryptFromFile(password, path);

            // Bóc tách chuỗi dữ liệu lớn thành từng dòng đơn lẻ để duyệt qua.
            String[] lines = plainTextCsv.split(System.lineSeparator());

            // Lớp phòng thủ dự phòng nếu file cũ được ghi bằng ký hiệu ngắt dòng cứng.
            if (lines.length == 1 && lines[0].contains("\n")) {
                lines = plainTextCsv.split("\n");
            }

            // Vòng lặp bỏ qua dòng vị trí số 0 vì nó là hàng chứa tiêu đề.
            for (int i = 1; i < lines.length; i++) {
                String line = lines[i].trim();
                if (line.isEmpty()) {
                    continue;
                }

                // Cắt nhỏ dữ liệu trong một dòng bằng dấu phẩy và không bỏ qua các cột trống.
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

                    // Tiến hành tạo dựng lại đối tượng nguyên thủy từ các thông số đọc được.
                    if ("INCOME".equalsIgnoreCase(typeString)) {
                        transactionList.add(new Income(id, amount, date, note, category, wallet, extraField));
                    } else if ("EXPENSE".equalsIgnoreCase(typeString)) {
                        transactionList.add(new Expense(id, amount, date, note, category, wallet, extraField));
                    }
                } catch (Exception e) {
                    System.err.println("[Secure Storage] Đã bỏ qua một dòng do chứa định dạng dữ liệu không hợp lệ.");
                }
            }
            System.out.println("[Secure Storage] Giải mã và đọc dữ liệu thành công.");
        } catch (Exception e) {
            System.err.println("[Secure Storage] Lỗi giải mã, có thể do sai mật khẩu hoặc file bị hỏng: " + e.getMessage() + ".");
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