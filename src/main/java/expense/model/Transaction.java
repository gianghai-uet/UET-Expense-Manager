package expense.model;

import expense.enums.TransactionType;
import java.time.LocalDate;

/**
 *  Khai bao va dinh nghia lop truu tuong (khong the dung tao doi tuong truc tiep)
 *  ma dong vai tro lam lop cha chung, cac lop ke thua bat buoc phai trien khai cac
 *  phuong thuc truy tuong.
 */
public abstract class Transaction {
    protected String id;
    protected double amount;
    protected LocalDate date;
    protected String note;
    protected String category;
    protected String wallet;

    /**
     * Dinh nghia Constructor co tham so => khong goi default Constructor nua/
     */
    public Transaction(String id, double amount, LocalDate date, String note, String category, String wallet) {
        this.id = id;
        this.amount = amount;
        this.date = date;
        this.note = note;
        this.category = category;
        this.wallet = wallet;
    }

    /**
     * Khai bao getter.
     */
    public String getId() {
        return id;
    }
    public double getAmount() {
        return amount;
    }
    public LocalDate getDate() {
        return date;
    }
    public String getNote() {
        return note;
    }
    public String getCategory() {
        return category;
    }
    public String getWallet() {
        return wallet;
    }

    // Goi phuong thuc truu tuong
    public abstract TransactionType getType();
    public abstract double getSignedAmount();

    @Override
    public String toString() {
        return String.format("[%s] ID: %s | Số tiền: %,.0f VND | Ngày: %s | Danh mục: %s | Ví: %s | Ghi chú: %s",
                getType(),id, amount, date, category, wallet, note);
    }
}

