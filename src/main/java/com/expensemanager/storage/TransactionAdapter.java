package com.expensemanager.storage;

import com.google.gson.*;
import com.expensemanager.model.Expense;
import com.expensemanager.model.Income;
import com.expensemanager.model.RecurringExpense;
import com.expensemanager.model.Transaction;
import java.lang.reflect.Type;

public class TransactionAdapter implements JsonSerializer<Transaction>, JsonDeserializer<Transaction> {
    private static final String CLASS_TYPE_KEY = "classType";
    private static final String TYPE_INCOME = "INCOME";
    private static final String TYPE_RECURRING = "RECURRING";
    private static final String TYPE_EXPENSE = "EXPENSE";

    @Override
    public JsonElement serialize(Transaction src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject jsonObject;
        if (src instanceof RecurringExpense) {
            jsonObject = context.serialize(src, RecurringExpense.class).getAsJsonObject();
            jsonObject.addProperty(CLASS_TYPE_KEY, TYPE_RECURRING);
        } else if (src instanceof Expense) {
            jsonObject = context.serialize(src, Expense.class).getAsJsonObject();
            jsonObject.addProperty(CLASS_TYPE_KEY, TYPE_EXPENSE);
        } else if (src instanceof Income) {
            jsonObject = context.serialize(src, Income.class).getAsJsonObject();
            jsonObject.addProperty(CLASS_TYPE_KEY, TYPE_INCOME);
        } else {
            jsonObject = context.serialize(src, Transaction.class).getAsJsonObject();
        }
        return jsonObject;
    }

    @Override
    public Transaction deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject jsonObject = json.getAsJsonObject();
        if (!jsonObject.has(CLASS_TYPE_KEY)) {
            throw new JsonParseException("Khong tim thay thuoc tinh '" + CLASS_TYPE_KEY + "'.");
        }
        String classType = jsonObject.get(CLASS_TYPE_KEY).getAsString();
        switch (classType) {
            case TYPE_INCOME: return context.deserialize(json, Income.class);
            case TYPE_RECURRING: return context.deserialize(json, RecurringExpense.class);
            case TYPE_EXPENSE: return context.deserialize(json, Expense.class);
            default: throw new JsonParseException("Class con khong hop le: " + classType);
        }
    }
}