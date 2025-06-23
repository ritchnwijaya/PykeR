package model;

import java.util.ArrayList;
import java.util.List;
import dao.TransactionDAO;

public class TransactionManager {

    public List<Transaction> getAllTransactions(int userId) {
        return TransactionDAO.getTransactionsByUser(userId);
    }

    public Transaction getById(int userID, int id) {
        for (Transaction t : getAllTransactions(userID)) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }
/*
    public void updateTransaction(int id, String newName, double newAmount, String newCategory, LocalDate newDate) {
        Transaction t = getById(id);
        if (t != null) {
            t.setName(newName);
            t.setAmount(newAmount);
            t.setCategory(newCategory);
            t.setDate(newDate);
        }
    }
*/

    public double getTotalIncome(int userID) {
        double income = 0;
        for(Transaction t: getAllTransactions(userID)) {
            if(t.getType().equals("income")){
                income += t.getAmount();
            }
        }
        return income;
    }

    public double getTotalExpense(int userID) {
        double expense = 0;
        for(Transaction t: getAllTransactions(userID)) {
            if(t.getType().equals("expense")){
                expense += t.getAmount();
            }
        }
        return expense;
    }

    public double getBalance(int userID) {
        return getTotalIncome(userID) - getTotalExpense(userID);
    }

    public static List<Transaction> getFilteredTransactions(int userId, String category, String year, String month) {
        List<Transaction> all = TransactionDAO.getTransactionsByUser(userId);
        List<Transaction> filtered = new ArrayList<>();

        for (Transaction t : all) {
            boolean matchesCategory = category.equals("none") || t.getCategory().equals(category);
            boolean matchesYear = year.equals("none") || String.valueOf(t.getDate().getYear()).equals(year);
            boolean matchesMonth = true;

            if (!month.equals("none")) {
                String formattedMonth = String.format("%02d", Integer.parseInt(month));
                String monthPart = t.getDate().toString().split("-")[1]; // MM
                matchesMonth = formattedMonth.equals(monthPart);
            }

            if (matchesCategory && matchesYear && matchesMonth) {
                filtered.add(t);
            }
        }

        return filtered;
    }

    public static List<Transaction> getFilteredTransactions(int userId, String year, String month) {
        List<Transaction> all = TransactionDAO.getTransactionsByUser(userId);
        List<Transaction> filtered = new ArrayList<>();

        for (Transaction t : all) {
            boolean matchesYear = year.equals("none") || String.valueOf(t.getDate().getYear()).equals(year);
            boolean matchesMonth = true;

            if (!month.equals("none")) {
                String formattedMonth = String.format("%02d", Integer.parseInt(month));
                String monthPart = t.getDate().toString().split("-")[1]; // MM
                matchesMonth = formattedMonth.equals(monthPart);
            }

            if (matchesYear && matchesMonth) {
                filtered.add(t);
            }
        }

        return filtered;
    }

}

