package MainApp;

import model.*;
import dao.*;
import model.TransactionManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class UnitTest {
    public static void main(String[] args) {
        //test 1 = creating a user (sign up)
        User testUser = new User("TestUser", "123");
        System.out.println("Test 1 = Username : " + testUser.getUsername() + "\nPassword : " + testUser.getPassword());
        //UserDAO.insertUser(testUser);

        //test 2 = getting a user (log in)
        User loggedTestUser = UserDAO.getUser("TestUser");
        if (loggedTestUser != null && loggedTestUser.getUsername().equals("TestUser")) {
            System.out.println("Test 2 = User created and fetched.");
        } else {
            System.out.println("Test 2 failed = User not found.");
        }
        int userId = loggedTestUser.getId();

        //test 3 = creating a transaction

        LocalDate date = LocalDate.parse("2020-01-08");
        Transaction test_transaction = new Transaction("Eating out with friends", 45, "expense", "Food",date);
        TransactionDAO.insertTransaction(test_transaction, userId);
        List<Transaction> transactions = TransactionDAO.getTransactionsByUser(userId);
        if (!transactions.isEmpty()) {
            System.out.println("Test 3 = Transaction added.");
        } else {
            System.out.println("Test 3 failed = No transactions found.");
        }

        //test 4 = deleting a transaction

        int transactionId = TransactionDAO.getTransactionsByUser(userId).get(0).getId();
        TransactionDAO.deleteTransactionByUser(transactionId, userId);

        TransactionManager test = new TransactionManager();
        List<Transaction> after = test.getAllTransactions(userId);
        boolean exists = false;
        for (Transaction t : after) {
            if (t.getId() == transactionId) {
                exists = true;
                break;
            }
        }

        if (!exists) {
            System.out.println("Test 4 = Transaction was deleted.");
        } else {
            System.out.println("Test 4 failed = Transaction still exists.");
        }


        //test 5 = updating / editing a transaction
        //Transaction updateTest = new Transaction("Coffee", 3, "expense", "Food", date);
        //TransactionDAO.insertTransaction(updateTest, userId);

        List<Transaction> transaction_List = TransactionDAO.getTransactionsByUser(userId);
        Transaction testToUpdate = transaction_List.get(0);
        int id = testToUpdate.getId();
        testToUpdate.setId(id);
        testToUpdate.setName("Updated Coffee");
        testToUpdate.setAmount(5);

        TransactionDAO.updateTransaction(testToUpdate, userId);

        Transaction updated = TransactionDAO.getTransactionsByUser(userId).get(0);
        if (updated.getName().equals("Updated Coffee") && updated.getAmount() == 5.0) {
            System.out.println("Test 5 = Transaction updated.");
        } else {
            System.out.println("Test 5 failed = Update did not apply.");
        }

        //test 6 = showing the income/expense/balance
        double income = test.getTotalIncome();
        double expense = test.getTotalExpense();
        double balance = test.getBalance();
        System.out.println("Test 6 = income : " +  income + "Expense : " + expense + "Balance : " + balance);

        //test 7 = showing transactions filtered by month

        //test 8 = showing transactions filtered by category




    }
}
