package expense.storage;

import expense.model.Transaction;
import expense.model.Income;
import expense.model.Expense;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * CsvStorage trien khai interface Storage.
 */
public class CsvStorage implements Storage {

    private static final String CSV_HEADER = "Type,ID,Amount,Date,Category,Wallet,Note,ExtraField";

    /**
     * Mo file de ghi du lieu.
     * @param transactions
     * @param path
     */
    @Override
    public void save(List<Transaction> transactions, String path) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            // Ghi dong tieu de
            writer.write(CSV_HEADER);
            writer.newLine();

            for (Transaction t : transactions) {

                String extraField = (t instanceof Income) ? ((Income) t).getSource() : ((Expense) t).getPaymentMethod();
                // Neu la Income thi lay source, neu la Expense thi lay paymentMethod
                String line = String.join(",",  // Tao 1 dong du lieu CSV tu cac thuoc tinh cua Transaction
                        t.getType().toString(),
                        t.getId(),
                        String.valueOf(t.getAmount()),
                        t.getDate().toString(),
                        escapeCsv(t.getCategory()),
                        escapeCsv(t.getWallet()),
                        escapeCsv(t.getNote()),
                        escapeCsv(extraField) // Dung escapeCsv de tranh loi khi co dau phay trong du lieu
                );
                writer.write(line);
                writer.newLine(); // Ghi tung dong vao file
            }
            System.out.println(" [Storage] Ghi file CSV thành công: " + path);
        } catch (IOException e) {
            System.err.println(" [Storage] Lỗi ghi file CSV: " + e.getMessage());
        }
    }

    /**
     * Khoi tao danh sach rong de chua du lieu doc tu file.
     * @param path
     * @return
     */
    @Override
    public List<Transaction> load(String path) {
        List<Transaction> list = new ArrayList<>();
        File file = new File(path); // Tao doi tuong File tu duong dan

        // Khoi tao file trong neu chua ton tai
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

        // Doc du lieu tu file CSV
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Doc bo dong tieu de

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] data = line.split(",", -1);
                if (data.length < 8) continue; // Dam bao co du 8 truong HEADER

                try {
                    String typeStr = data[0];
                    String id = data[1];
                    double amount = Double.parseDouble(data[2]);
                    LocalDate date = LocalDate.parse(data[3]);
                    String category = unescapeCsv(data[4]);
                    String wallet = unescapeCsv(data[5]);
                    String note = unescapeCsv(data[6]);
                    String extraField = unescapeCsv(data[7]); //Parse du lieu tu chuoi sang kieu tuong ung (double, LocalDate)

                    // Khoi tao dung doi tuong (Da Hinh) de tranh loi ep kieu, neu loi bo qua dong do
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

    /**
     * escapeCsv thay dau phay bang "\," de tranh loi ghi file.
     * @param val
     * @return
     */
    private String escapeCsv(String val) {
        if (val == null) return "";
        return val.replace(",", "\\,");
    }

    /**
     * unescapeCsv khoi phuc lai dau phay khi doc file.
     * @param val
     * @return
     */
    private String unescapeCsv(String val) {
        if (val == null) return "";
        return val.replace("\\,", ",");
    }
}