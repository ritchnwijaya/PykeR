package model;

import java.util.List;
import dao.TransactionDAO;

public class TransactionManager {

    public void addTransaction(Transaction t, int userId) {
        TransactionDAO.insertTransaction(t, userId);
    }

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

    public void deleteTransaction(int id) {
        Transaction t = getById(id);
        if (t != null) {
            transactions.remove(t);
        }
        for (int i = 0; i < transactions.size(); i++) {
            transactions.get(i).setId(i + 1);
        }
    }*/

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
}

