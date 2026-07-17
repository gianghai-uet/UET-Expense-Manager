package expense.storage;

import com.google.gson.*;
import expense.model.Expense;
import expense.model.Income;
import expense.model.Transaction;
import java.lang.reflect.Type;

/**
 * Khai bao class co cai dat 2 interface JsonSerializer,JsonDeserializer
 * co nhiem vu chuyen tu doi tuong Transaction sang doi tuong JSON va nguoc lai.
 */
public class TransactionAdapter implements JsonSerializer<Transaction>, JsonDeserializer<Transaction> {
    /**
     * Chuyen doi tu doi tuong Transaction sang JSON.
     * @param src
     * @param typeOfSrc
     * @param context
     * @return
     */
    @Override
    public JsonElement serialize(Transaction src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject jsonObject = context.serialize(src).getAsJsonObject(); //Chuyen doi tuong src thanh 1 doi tuong JSON
        jsonObject.addProperty("type", src.getType().toString()); //Them 1 cap key-value vao JSON
        return jsonObject;
    }

    /**
     * Chuyen doi tu doi tuong JSON ve Transaction.
     * @param json
     * @param typeOfT
     * @param context
     * @return
     * @throws JsonParseException
     */
    @Override
    public Transaction deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject jsonObject = json.getAsJsonObject(); //Chuyen doi phan tu JSON dau vao thanh 1 JsonObject de truy xuat attribute
        JsonPrimitive typeJsonPrimitive = jsonObject.getAsJsonPrimitive("type"); // Tim kiem thuoc tinh co key la type trong chuoi JSON
        if (typeJsonPrimitive == null) {
            throw new JsonParseException("Không tìm được thuộc tính 'type' để xác định loại giao dịch");
        }
        String type = typeJsonPrimitive.getAsString(); // Lay gia tri cua thuoc tinh type duoi dang String
        if ("INCOME".equalsIgnoreCase(type)) { // Neu gia tri la INCOME thi dong tra ve bat Gson parse JSON thanh 1 doi tuong lop Income
            return context.deserialize(json, Income.class);
        } else if ("EXPENSE".equalsIgnoreCase(type)) {
            return context.deserialize(json, Expense.class);
        } else {
            throw new JsonParseException("Loại giao dịch không hợp lệ: " + type);
        }
    }
}
