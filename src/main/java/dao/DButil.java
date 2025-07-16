package dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class DButil {
    private static final String URL = "jdbc:postgresql://dpg-d1gk0n7fte5s738oc6h0-a.oregon-postgres.render.com:5432/pykerdb_mpcs?sslmode=require";
    private static final String USER = "pykerdb_user";
    private static final String PASSWORD = "m76Sp5pKMVdA0eZKQZqtTGGZIpcYI51h";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
