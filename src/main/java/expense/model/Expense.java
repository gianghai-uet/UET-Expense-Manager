package expense.model;

import expense.enums.TransactionType;
import java.time.LocalDate;

/**
 * Khai bao va dinh nghia lop Expense duoc ke thua tu lop truu tuong Transaction
 */
public class Expense extends Transaction {
    private String paymentMethod; // Thuoc tinh rieng cua Expense

    /**
     * Constructor cua lop Expense.
     * @param id
     * @param amount
     * @param date
     * @param note
     * @param category
     * @param wallet
     * @param paymentMethod
     */
    public Expense(String id, double amount, LocalDate date, String note, String category, String wallet, String paymentMethod) {
        super(id, amount, date, note, category, wallet);
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentMethod() { // Phuong thuc thanh toan rieng cua Expense
        return paymentMethod;
    }

    @Override
    public TransactionType getType() {
        return TransactionType.EXPENSE;
    }

    @Override
    public double getSignedAmount() {
        return -amount; // Chi tieu mang dau am
    }
    @Override
    public String toString() {
        return super.toString() + " | Phương thức thanh toán: " + paymentMethod;
    }
}
