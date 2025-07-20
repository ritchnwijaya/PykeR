package dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class DButil {
    private static final String URL = "jdbc:postgresql://dpg-d1ukv46r433s73esmvc0-a.oregon-postgres.render.com:5432/pykerdb_zlo6?sslmode=require";
    private static final String USER = "pykerdb_user";
    private static final String PASSWORD = "8GWVksaTcQfXQiISQdD73PXU8GoovkHN";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
