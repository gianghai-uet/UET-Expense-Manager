package com.expensemanager.storage;

import com.expensemanager.model.Transaction;
import java.util.List;

public interface Storage {
    void save(List<Transaction> transactions, String path);
    List<Transaction> load(String path);
}