package com.expensemanager.storage;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.expensemanager.model.Transaction;

import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JsonStorage implements Storage {
    private final Gson gson;

    public JsonStorage() {
        // Đã xóa mớ Anonymous Class lộn xộn cũ.
        // Đăng ký TransactionAdapter của Minh và thêm Adapter cho LocalDate.
        this.gson = new GsonBuilder()
                .registerTypeAdapter(Transaction.class, new TransactionAdapter())
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, typeOfSrc, context) -> new JsonPrimitive(src.toString()))
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, typeOfT, context) -> LocalDate.parse(json.getAsString()))
                .setPrettyPrinting()
                .create();
    }

    @Override
    public void save(List<Transaction> transactions, String path) {
        try (Writer writer = new FileWriter(path)) {
            gson.toJson(transactions, writer);
            System.out.println(" [Storage] Ghi file JSON thành công: " + path);
        } catch (IOException e) {
            System.err.println(" [Storage] Lỗi khi ghi file JSON: " + e.getMessage());
        }
    }

    @Override
    public List<Transaction> load(String path) {
        File file = new File(path);
        if (!file.exists()) {
            System.out.println(" [Storage] Khởi tạo file JSON mới");
            save(new ArrayList<>(), path);
            return new ArrayList<>();
        }

        try (Reader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<Transaction>>() {}.getType();
            List<Transaction> temp = gson.fromJson(reader, listType);
            return temp != null ? temp : new ArrayList<>();
        } catch (IOException e) {
            System.err.println(" [Storage] Lỗi khi đọc file JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}