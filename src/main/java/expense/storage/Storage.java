package expense.storage;

import expense.model.Transaction;
import java.util.List;
public interface Storage {
    void save(List<Transaction> transactions, String path); //Phuong thuc truu tuong de cac class co the implement va tu dinh nghia lai
    List<Transaction> load(String path);
}
