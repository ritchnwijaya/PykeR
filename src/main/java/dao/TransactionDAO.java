package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import model.Transaction;

public class TransactionDAO {

    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_AMOUNT = "amount";
    private static final String COL_TYPE = "type";
    private static final String COL_CATEGORY = "category";
    private static final String COL_DATE = "date";

    private TransactionDAO() {}

    public static void insertTransaction(final Transaction transaction, final int userId) {
        final String sql = "INSERT INTO transactions (user_id, name, amount, type, category, date) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, transaction.getName());
            stmt.setDouble(3, transaction.getAmount());
            stmt.setString(4, transaction.getType());
            stmt.setString(5, transaction.getCategory());
            stmt.setDate(6, Date.valueOf(transaction.getDate()));

            stmt.executeUpdate();

        } catch (Exception e) {
            System.err.println("Error inserting transaction:");
            e.printStackTrace();
        }
    }

    public static List<Transaction> getTransactionsByUser(final int userId) {
        final String sql = "SELECT id, name, amount, type, category, date FROM transactions WHERE user_id = ? ORDER BY date DESC";
        List<Transaction> transactions = new ArrayList<>();

        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Transaction t = new Transaction(
                        rs.getString(COL_NAME),
                        rs.getDouble(COL_AMOUNT),
                        rs.getString(COL_TYPE),
                        rs.getString(COL_CATEGORY),
                        rs.getDate(COL_DATE).toLocalDate()
                );
                t.setId(rs.getInt(COL_ID));
                transactions.add(t);
            }

        } catch (Exception e) {
            System.err.println("Error fetching transactions:");
            e.printStackTrace();
        }

        return transactions;
    }

    public static void deleteTransactionByUser(final int transactionId, final int userId) {
        final String sql = "DELETE FROM transactions WHERE id = ? AND user_id = ?";

        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, transactionId);
            stmt.setInt(2, userId);
            stmt.executeUpdate();

        } catch (Exception e) {
            System.err.println("Error deleting transaction:");
            e.printStackTrace();
        }
    }

    public static void updateTransaction(final Transaction transaction, final int userId) {
        final String sql = "UPDATE transactions SET name = ?, amount = ?, type = ?, category = ?, date = ? WHERE id = ? AND user_id = ?";

        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, transaction.getName());
            stmt.setDouble(2, transaction.getAmount());
            stmt.setString(3, transaction.getType());
            stmt.setString(4, transaction.getCategory());
            stmt.setDate(5, Date.valueOf(transaction.getDate()));
            stmt.setInt(6, transaction.getId());
            stmt.setInt(7, userId);

            stmt.executeUpdate();

        } catch (Exception e) {
            System.err.println("Error updating transaction:");
            e.printStackTrace();
        }
    }
}
