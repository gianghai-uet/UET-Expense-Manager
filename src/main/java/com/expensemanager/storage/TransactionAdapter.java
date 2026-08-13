package com.expensemanager.storage;

import com.expensemanager.model.Expense;
import com.expensemanager.model.Income;
import com.expensemanager.model.RecurringExpense;
import com.expensemanager.model.Transaction;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;

/**
 * Lớp bộ điều hướng giúp thư viện Gson hiểu và xử lý được tính đa hình của các đối tượng giao dịch.
 */
public class TransactionAdapter implements JsonSerializer<Transaction>, JsonDeserializer<Transaction> {

    // Khai báo các hằng số để định danh loại đối tượng khi chuyển đổi thành chuỗi JSON.
    private static final String CLASS_TYPE_KEY = "classType";
    private static final String TYPE_INCOME = "INCOME";
    private static final String TYPE_RECURRING = "RECURRING";
    private static final String TYPE_EXPENSE = "EXPENSE";

    @Override
    public JsonElement serialize(Transaction source, Type typeOfSource, JsonSerializationContext context) {
        JsonObject jsonObject;

        // Kiểm tra kiểu thực sự của đối tượng con và gắn thẻ định danh tương ứng.
        if (source instanceof RecurringExpense) {
            jsonObject = context.serialize(source, RecurringExpense.class).getAsJsonObject();
            jsonObject.addProperty(CLASS_TYPE_KEY, TYPE_RECURRING);
        } else if (source instanceof Expense) {
            jsonObject = context.serialize(source, Expense.class).getAsJsonObject();
            jsonObject.addProperty(CLASS_TYPE_KEY, TYPE_EXPENSE);
        } else if (source instanceof Income) {
            jsonObject = context.serialize(source, Income.class).getAsJsonObject();
            jsonObject.addProperty(CLASS_TYPE_KEY, TYPE_INCOME);
        } else {
            // Đề phòng trường hợp đối tượng thuộc một lớp con chưa được nhận diện.
            jsonObject = context.serialize(source, Transaction.class).getAsJsonObject();
        }

        return jsonObject;
    }

    @Override
    public Transaction deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject jsonObject = json.getAsJsonObject();

        // Chặn lỗi nếu chuỗi JSON bị thiếu thẻ định danh lớp.
        if (!jsonObject.has(CLASS_TYPE_KEY)) {
            throw new JsonParseException("Không tìm thấy thuộc tính định danh '" + CLASS_TYPE_KEY + "' trong dữ liệu.");
        }

        String classType = jsonObject.get(CLASS_TYPE_KEY).getAsString();

        // Đọc thẻ định danh và yêu cầu Gson khởi tạo đúng lớp đối tượng con tương ứng.
        switch (classType) {
            case TYPE_INCOME:
                return context.deserialize(json, Income.class);
            case TYPE_RECURRING:
                return context.deserialize(json, RecurringExpense.class);
            case TYPE_EXPENSE:
                return context.deserialize(json, Expense.class);
            default:
                throw new JsonParseException("Lớp đối tượng con không hợp lệ hoặc không được hỗ trợ: " + classType + ".");
        }
    }
}