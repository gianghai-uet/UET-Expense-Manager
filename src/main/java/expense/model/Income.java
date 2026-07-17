package expense.model;

import expense.enums.TransactionType;
import java.time.LocalDate;

/**
 * Khai bao va dinh nghia class con Income ke thua lop cha Transaction.
 */
public class Income extends Transaction {
    private String source; // Nguon thu nhap rieng cua Income

    /**
     * Constructor, phai khai bao super vi lop cha khong khai bao Constructor mac dinh.
     * @param id
     * @param amount
     * @param date
     * @param note
     * @param category
     * @param wallet
     * @param source
     */
    public Income(String id, double amount, LocalDate date, String note, String category, String wallet, String source) {
        super(id, amount, date, note, category, wallet); // Vi lop cha khong goi constructor mac dinh nen ta phai dung super o dong dau tien
        this.source = source;
    }

    /**
     * Getter.
     * @return
     */
    public String getSource() {
        return source;
    }

    /**
     * Ghi de phuong thuc lop cha
     * @return
     */
    @Override
    public TransactionType getType() {
        return TransactionType.INCOME;
    }

    @Override
    public double getSignedAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return super.toString() + " | Nguồn thu: " + source;
    }
}
