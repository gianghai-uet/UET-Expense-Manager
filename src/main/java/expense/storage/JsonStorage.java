package expense.storage;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import expense.model.Transaction;
import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Dinh nghia class ke thua tu interface Storage
 */
public class JsonStorage implements Storage {
    private final Gson gson; // La hang so, gan 1 lan khong thay doi duoc

    /**
     * Constructor.
     */
    public JsonStorage() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(Transaction.class, new TransactionAdapter())
                //Bo xu ly rieng cho lop Transaction giup Gson biet can tao ra doi tuong con nao khi doc file
                .registerTypeAdapter(LocalDate.class,(JsonSerializer<LocalDate>) (src, typeOfSrc, context) -> new JsonPrimitive(src.toString()))
                // Cau hinh cach Gson chuyen doi kieu LocalDate thanh chuoi JSON vaf nguoc lai
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, typeOff, context) -> LocalDate.parse(json.getAsString()))
                .setPrettyPrinting()
                // Dinh dang file JSON dau ra, co xuong dong va thut le
                .create();
    }

    @Override
    public void save(List<Transaction> transactions, String path) {
        try (Writer writer = new FileWriter(path)) {
            gson.toJson(transactions, writer); // Chuyen List<Transaction> thanh JSON, dua vao writer de ghi vao file theo path
            System.out.println("[Storage] Ghi thành công file JSON: " + path);
        } catch (IOException e) {
            System.err.println("[Storage] Lỗi ghi file JSON: " + e.getMessage());
        }
    }

    @Override
    public List<Transaction> load(String path) {
        List<Transaction> list = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) {
            System.out.println("[Storage] File " + path + " chưa có. Khởi tạo file JSON rỗng");
            try {
                if (file.createNewFile()) {
                    try (Writer writer = new FileWriter(file)) {
                        writer.write("[]");
                    }
                }
            } catch (IOException e) {
                System.err.println("[Storage] Lỗi khởi tạo file Json rỗng: " + e.getMessage());
                return list;
            }
            return list;
        }
        try (Reader reader = new FileReader(file)) {
            Type listType = new TypeToken<List<Transaction>>() {}.getType(); //Khi chay code kieu Generic (Transaction) bi xoa => Giu lai thong tin ve kieu du lieu
            List<Transaction> temp = gson.fromJson(reader, listType); //Doc du lieu tu reader, chuyen doi JSON sang List<Transaction>
            if (temp != null) {
                list = temp;
            }
            System.out.println("[Storage] Đọc dữ liệu từ file JSON");
        } catch (IOException e) {
            System.err.println("[Storage] Lỗi đọc file JSON: " + e.getMessage());
        }
        return list;
    }
}
