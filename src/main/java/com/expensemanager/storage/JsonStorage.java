package com.expensemanager.storage;

import com.expensemanager.model.Transaction;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JsonStorage implements Storage {
    private final Gson gson;

    public JsonStorage() {
        // Khởi tạo Gson với các Adapter chuyên dụng để đọc ghi các đối tượng thời gian và đa hình.
        this.gson = new GsonBuilder()
                .registerTypeAdapter(Transaction.class, new TransactionAdapter())
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, typeOfSrc, context) -> new JsonPrimitive(src.toString()))
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, typeOfT, context) -> LocalDate.parse(json.getAsString()))
                .setPrettyPrinting()
                .create();
    }

    @Override
    public void save(List<Transaction> transactions, String path) {
        // Sử dụng khối try-with-resources để luồng ghi tự động đóng lại khi hoàn tất.
        try (Writer writer = new FileWriter(path)) {
            gson.toJson(transactions, writer);
            System.out.println("[Storage] Ghi file JSON thành công tại: " + path + ".");
        } catch (IOException e) {
            System.err.println("[Storage] Lỗi khi ghi file JSON: " + e.getMessage() + ".");
        }
    }

    @Override
    public List<Transaction> load(String path) {
        File file = new File(path);

        // Tạo file JSON rỗng mới nếu hệ thống chưa tìm thấy file để đọc.
        if (!file.exists()) {
            System.out.println("[Storage] Khởi tạo file JSON rỗng mới.");
            save(new ArrayList<>(), path);
            return new ArrayList<>();
        }

        // Tiến hành đọc dữ liệu từ ổ cứng và chuyển đổi lại thành danh sách đối tượng Java.
        try (Reader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<Transaction>>() {}.getType();
            List<Transaction> temporaryList = gson.fromJson(reader, listType);
            return temporaryList != null ? temporaryList : new ArrayList<>();
        } catch (IOException e) {
            System.err.println("[Storage] Lỗi khi đọc file JSON: " + e.getMessage() + ".");
            return new ArrayList<>();
        }
    }
}