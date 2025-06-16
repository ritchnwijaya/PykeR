package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.Transaction;

public class TransactionDAO {

    // Insert a transaction for a given user
    public static void insertTransaction(Transaction transaction, int userId) {
        String sql = "INSERT INTO transactions (user_id, name, amount, type, category, date) VALUES (?, ?, ?, ?, ?, ?)";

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
            e.printStackTrace();
        }
    }

    // Fetch all transactions for a given user
    public static List<Transaction> getTransactionsByUser(int userId) {
        String sql = "SELECT id, name, amount, type, category, date FROM transactions WHERE user_id = ? ORDER BY date DESC";
        List<Transaction> transactions = new ArrayList<>();

        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Transaction t = new Transaction(
                        rs.getString("name"),
                        rs.getDouble("amount"),
                        rs.getString("type"),
                        rs.getString("category"),
                        rs.getDate("date").toLocalDate()
                );
                t.setId(rs.getInt("id"));
                transactions.add(t);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return transactions;
    }

    // Optionally: delete a transaction

    public static void deleteTransactionByUser(int transactionsId, int userId) {
        String sql = "DELETE FROM transactions WHERE id = ? and user_id = ?";
        try (Connection conn = DButil.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setInt(1, transactionsId);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Get paginated transactions for a user
    public static List<Transaction> getTransactionsByPage(int userId, int limit, int offset) {
        String sql = "SELECT id, name, amount, type, category, date FROM transactions WHERE user_id = ? ORDER BY date DESC LIMIT ? OFFSET ?";
        List<Transaction> transactions = new ArrayList<>();

        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Transaction t = new Transaction(
                        rs.getString("name"),
                        rs.getDouble("amount"),
                        rs.getString("type"),
                        rs.getString("category"),
                        rs.getDate("date").toLocalDate()
                );
                t.setId(rs.getInt("id"));
                transactions.add(t);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return transactions;
    }

    // Count total transactions for a user
    public static int countTransactionsByUser(int userId) {
        String sql = "SELECT COUNT(*) FROM transactions WHERE user_id = ?";

        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public static void updateTransaction(Transaction transaction, int userId) {
        String sql = "UPDATE transactions SET name = ?, amount = ?, type = ?, category = ?, date = ? WHERE id = ? AND user_id = ?";
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, transaction.getName());
            stmt.setDouble(2, transaction.getAmount());
            stmt.setString(3, transaction.getType());
            stmt.setString(4, transaction.getCategory());
            stmt.setDate(5, java.sql.Date.valueOf(transaction.getDate()));
            stmt.setInt(6, transaction.getId());
            stmt.setInt(7, userId);

            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }





}