package com.expensemanager.storage;

import com.expensemanager.model.Transaction;
import java.util.List;

public class StorageContext {
    private Storage strategy;

    public StorageContext(Storage strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(Storage strategy) {
        this.strategy = strategy;
    }

    public void save(List<Transaction> transactions, String path) {
        strategy.save(transactions, path);
    }

    public List<Transaction> load(String path) {
        return strategy.load(path);
    }
}