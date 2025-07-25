import dao.UserDAO;
import dao.TransactionDAO;
import model.TransactionManager;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import model.User;
import model.Transaction;
import java.time.LocalDate;
import java.util.List;

public class UnitTesting {
    //test for user class
    @Test
    public void testUserConstructorWithId() {
        User user = new User(1, "Test", "Test123");
        assertEquals(1, user.getId());
        assertEquals("Test", user.getUsername());
        assertEquals("Test123", user.getPassword());
    }

    @Test
    public void testUserConstructorWithoutId() {
        User testUser = new User("TESTING", "12345678");
        assertEquals("TESTING", testUser.getUsername());
        assertEquals("12345678", testUser.getPassword());
    }

    //test for userDAO class
    @Test
    public void testUserDAOFunctions() {
        User user = new User("RitchTest", "pass123");
        // to test if the account exist or not in the database
        //assertFalse(UserDAO.userExists("RitchTest"));
        // Insert into DB
        //UserDAO.insertUser(user);
        // Now after inserting it should be there
        assertTrue(UserDAO.userExists("RitchTest"));
        // getUser() should return correct User
        User loggedTestUser = UserDAO.getUser("RitchTest");
        assertNotNull(loggedTestUser);
        assertEquals("RitchTest", loggedTestUser.getUsername());
        assertEquals("pass123", loggedTestUser.getPassword());
    }

    //test for transaction class
    @Test
    public void testConstructorAndGetters() {
        String name = "Groceries";
        double amount = 25.50;
        String type = "expense";
        String category = "Food";
        LocalDate date = LocalDate.of(2025, 6, 20);

        Transaction transaction = new Transaction(name, amount, type, category, date);

        assertEquals(name, transaction.getName());
        assertEquals(amount, transaction.getAmount());
        assertEquals(type, transaction.getType());
        assertEquals(category, transaction.getCategory());
        assertEquals(date, transaction.getDate());
    }

    //test for TransactionManager class
    @Test
    public void testLoadFromDatabase() {
        TransactionManager manager = new TransactionManager();
        List<Transaction> result = manager.getAllTransactions(1); // userID 1 = thao
        assertNotNull(result);
    }

    @Test
    public void testTotalIncomeExpenseBalance(){
        User loggedUser = UserDAO.getUser("thao");
        int userID = loggedUser.getId();

        TransactionManager manager = new TransactionManager();
        manager.getAllTransactions(userID);
        assertEquals(25002.00, manager.getTotalIncome(), 0.0001);
        assertEquals(5961.91, manager.getTotalExpense(), 0.0001);
        assertEquals(19040.09, manager.getBalance(), 0.0001);
    }

    @Test
    public void testFilterTransactionByCategoryYearMonth() {

        User user = UserDAO.getUser("thao");
        assertNotNull(user, "User must exist in DB");
        int userId = user.getId();

        TransactionManager manager = new TransactionManager();
        manager.getAllTransactions(userId);

        // filtering
        List<Transaction> filtered = manager.getFilteredTransactions("Food", "2025", "3");
        for (Transaction t : filtered) {
            assertEquals("Food", t.getCategory());
            assertEquals(2025, t.getDate().getYear());
            assertEquals(3, t.getDate().getMonthValue());
        }
    }

    @Test
    public void testFilterTransactionByYearMonth() {

        User user = UserDAO.getUser("thao");
        assertNotNull(user, "User must exist in DB");
        int userId = user.getId();

        TransactionManager manager = new TransactionManager();
        manager.getAllTransactions(userId);

        // filtering
        List<Transaction> filtered = manager.getFilteredTransactions("2025", "3");
        for (Transaction t : filtered) {
            assertEquals(2025, t.getDate().getYear());
            assertEquals(3, t.getDate().getMonthValue());
        }
    }

    //test for transactionDAO class
    @Test
    public void testGetTransactionsByUser() {
        User user = UserDAO.getUser("thao");
        assertNotNull(user, "User must exist in DB");
        int userId = user.getId();

        Transaction testTransaction = new Transaction("FetchTest", 150.0, "expense", "TestCategory", LocalDate.of(2025, 6, 30));
        TransactionDAO.insertTransaction(testTransaction, userId);

        // Retrieve transactions
        List<Transaction> transactions = TransactionDAO.getTransactionsByUser(userId);

        boolean found = false;
        for (Transaction t : transactions) {
            if (t.getName().equals("FetchTest")) {
                assertEquals(150.0, t.getAmount());
                assertEquals("expense", t.getType());
                assertEquals("TestCategory", t.getCategory());
                assertEquals(LocalDate.of(2025, 6, 30), t.getDate());
                found = true;
                break;
            }
        }
    }

    @Test
    public void testInsertTransaction() {
        User user = UserDAO.getUser("thao");
        assertNotNull(user, "User must exist in DB");
        int userId = user.getId();

        Transaction transaction = new Transaction("TestInsert", 100.0, "income", "TestCat", LocalDate.of(2025, 7, 1));
        TransactionDAO.insertTransaction(transaction, userId);

        List<Transaction> transactions = TransactionDAO.getTransactionsByUser(userId);
        for (Transaction t : transactions) {
            if (t.getName().equals("TestInsert")) {
                assertEquals(100.0, t.getAmount());
                assertEquals("income", t.getType());
                assertEquals("TestCat", t.getCategory());
                assertEquals(LocalDate.of(2025, 7, 1), t.getDate());
                return;
            }
        }
    }

    @Test
    public void testDeleteTransactionByUser() {
        User user = UserDAO.getUser("thao");
        assertNotNull(user, "User must exist in DB");
        int userId = user.getId();

        Transaction transaction = new Transaction("ToDelete", 150.0, "expense", "TempCat", LocalDate.of(2025, 7, 4));
        TransactionDAO.insertTransaction(transaction, userId);

        List<Transaction> transactions = TransactionDAO.getTransactionsByUser(userId);
        int deleteId = -1;
        for (Transaction t : transactions) {
            if (t.getName().equals("ToDelete") && t.getAmount() == 150.0) {
                deleteId = t.getId();
                break;
            }
        }

        if (deleteId == -1) {
            fail("Transaction not found for deletion");
        }

        TransactionDAO.deleteTransactionByUser(deleteId, userId);

        List<Transaction> afterDelete = TransactionDAO.getTransactionsByUser(userId);
        for (Transaction t : afterDelete) {
            if (t.getId() == deleteId) {
                fail("Transaction was not deleted");
            }
        }
    }

    @Test
    public void testUpdateTransaction() {
        User user = UserDAO.getUser("thao");
        assertNotNull(user, "User must exist in DB");
        int userId = user.getId();

        Transaction original = new Transaction("ToUpdate", 200.0, "expense", "Transportation", LocalDate.of(2025, 7, 2));
        TransactionDAO.insertTransaction(original, userId);

        List<Transaction> transactions = TransactionDAO.getTransactionsByUser(userId);
        for (Transaction t : transactions) {
            if (t.getName().equals("ToUpdate") && t.getAmount() == 200.0) {
                t.setName("UpdatedName");
                t.setAmount(300.0);
                t.setType("income");
                t.setCategory("Food");
                t.setDate(LocalDate.of(2025, 7, 3));

                TransactionDAO.updateTransaction(t, userId);
                break;
            }
        }

        List<Transaction> updatedList = TransactionDAO.getTransactionsByUser(userId);
        for (Transaction t : updatedList) {
            if (t.getName().equals("UpdatedName") && t.getAmount() == 300.0) {
                assertEquals("income", t.getType());
                assertEquals("Food", t.getCategory());
                assertEquals(LocalDate.of(2025, 7, 3), t.getDate());
                return;
            }
        }
    }
}





