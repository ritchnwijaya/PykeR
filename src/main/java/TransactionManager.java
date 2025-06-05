import java.time.LocalDate;
import java.util.*;

public class TransactionManager {
    private List<Transaction> transactions = new ArrayList<>();

    public void addTransaction(Transaction t) {
        t.setId(transactions.size() + 1);
        transactions.add(t);
    }

    public List<Transaction> getAllTransactions() {
        return transactions;
    }

    public Transaction getById(int id) {
        for (Transaction t : transactions) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    public void updateTransaction(int id, String newName, double newAmount, String newCategory, LocalDate newDate) {
        Transaction t = getById(id);
        if (t != null) {
            t.setName(newName);
            t.setAmount(newAmount);
            t.setCategory(newCategory);
            t.setDate(newDate);
        }
    }

    public void deleteTransaction(int id) {
        Transaction t = getById(id);
        if (t != null) {
            transactions.remove(t);
        }
        for (int i = 0; i < transactions.size(); i++) {
            transactions.get(i).setId(i + 1);
        }
    }

    public double getTotalIncome() {
        double income = 0;
        for(Transaction t: transactions) {
            if(t.getType().equals("income")){
                income += t.getAmount();
            }
        }
        return income;
    }

    public double getTotalExpense() {
        double expense = 0;
        for(Transaction t: transactions) {
            if(t.getType().equals("expense")){
                expense += t.getAmount();
            }
        }
        return expense;
    }

    public double getBalance() {
        return getTotalIncome() - getTotalExpense();
    }
}

