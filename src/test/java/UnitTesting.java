import dao.UserDAO;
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
    public void testTotalIncome_Expense_Balance(){
        User loggedUser = UserDAO.getUser("thao");
        int userID = loggedUser.getId();

        TransactionManager manager = new TransactionManager();
        manager.getAllTransactions(userID);
        assertEquals(23402.00, manager.getTotalIncome());
        assertEquals(4816.909999999999, manager.getTotalExpense());
        assertEquals(18585.09, manager.getBalance());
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





}
