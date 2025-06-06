package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import model.User;

public class UserDAO {

    public static boolean userExists(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void insertUser(User user) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = DButil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static User getUser(String username) {
        String sql = "SELECT id, username, password FROM users WHERE username = ?";
        try (Connection conn = DButil.getConnection();
             // A PreparedStatement lets you insert variables safely into SQL.
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            //This line replaces the ? in your SQL query with the actual username provided to the method.
            stmt.setString(1, username);
            // sends the SQL to the database and asks it to execute the query. The result of the query is returned as a ResultSet, which is like a table of data.
            ResultSet rs = stmt.executeQuery();

            // moves the cursor to the next row in the result (from the database)
            if (rs.next()) {
                //returns true if there is a row (=user was found).
                //returns false = username doesn’t exist in the table
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
