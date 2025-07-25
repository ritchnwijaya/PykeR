package model;

import dao.TransactionDAO;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;

public class TransactionManager {
    private List<Transaction> transactions = new ArrayList<>();

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public List<Transaction> getAllTransactions(int userId) {
        transactions = TransactionDAO.getTransactionsByUser(userId);
        return transactions;
    }

    public double getTotalIncome() {
        double income = 0;
        for (Transaction t : transactions) {
            if ("income".equalsIgnoreCase(t.getType())) {
                income += t.getAmount();
            }
        }
        return income;
    }

    public double getTotalExpense() {
        double expense = 0;
        for (Transaction t : transactions) {
            if ("expense".equalsIgnoreCase(t.getType())) {
                expense += t.getAmount();
            }
        }
        return expense;
    }

    public double getBalance() {
        return getTotalIncome() - getTotalExpense();
    }

    public List<Transaction> getFilteredTransactions(String category, String year, String month) {
        List<Transaction> filtered = new ArrayList<>();

        boolean filterByCategory = !category.equals("none");
        boolean filterByMonth = !month.equals("none");

        for (Transaction t : transactions) {
            boolean matchesCategory = !filterByCategory || t.getCategory().equals(category);
            boolean matchesYear = String.valueOf(t.getDate().getYear()).equals(year);
            boolean matchesMonth = true;

            if (filterByMonth) {
                int monthNumber;
                if (month.matches("\\d+")) {
                    monthNumber = Integer.parseInt(month);
                } else {
                    monthNumber = Month.valueOf(month.toUpperCase()).getValue();
                }
                matchesMonth = t.getDate().getMonthValue() == monthNumber;
            }

            if (matchesCategory && matchesYear && matchesMonth) {
                filtered.add(t);
            }
        }

        return filtered;
    }

    public List<Transaction> getFilteredTransactions(String year, String month) {
        return getFilteredTransactions("none", year, month);
    }
}
