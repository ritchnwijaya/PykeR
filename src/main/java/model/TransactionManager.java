package model;

import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dao.TransactionDAO;

public class TransactionManager {
    private List<Transaction> transactions;

    public List<Transaction> getAllTransactions(int userId) {
        this.transactions = TransactionDAO.getTransactionsByUser(userId);
        return transactions;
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

    public List<Transaction> getFilteredTransactions(String category, String year, String month) {
        List<Transaction> filtered = new ArrayList<>();

        for (Transaction t : transactions) {
            boolean matchesCategory = category.equals("None") || t.getCategory().equals(category);
            boolean matchesYear = String.valueOf(t.getDate().getYear()).equals(year);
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

    public List<Transaction> getFilteredTransactions(String year, String month) {
        List<Transaction> filtered = new ArrayList<>();

        for (Transaction t : transactions) {
            boolean matchesYear = String.valueOf(t.getDate().getYear()).equals(year);
            boolean matchesMonth = true;

            if (!month.equalsIgnoreCase("none")) {
                try {
                    // Convert month name (e.g. "January") to its numeric value
                    Month parsedMonth = Month.valueOf(month.toUpperCase(Locale.ENGLISH));
                    int monthNumber = parsedMonth.getValue(); // 1 to 12

                    matchesMonth = t.getDate().getMonthValue() == monthNumber;
                } catch (Exception e) {
                    matchesMonth = false; // invalid input, do not match
                }
            }


           /* if (!month.equals("none")) {
                String formattedMonth = String.format("%02d", Integer.parseInt(month));
                String monthPart = t.getDate().toString().split("-")[1]; // MM
                matchesMonth = formattedMonth.equals(monthPart);
            } */

            if (matchesYear && matchesMonth) {
                filtered.add(t);
            }
        }

        return filtered;
    }

}

