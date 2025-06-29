package dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class DButil {
    // the template for this is: "jdbc:postgresql://<host>:<port>/<database>" ,  ?sslmode=require (worked without it too but should be included) is for encryption/decryption overhead on every connection
    private static final String URL = "jdbc:postgresql://dpg-d1gk0n7fte5s738oc6h0-a.oregon-postgres.render.com:5432/pykerdb_mpcs?sslmode=require";
    private static final String USER = "pykerdb_user";
    private static final String PASSWORD = "m76Sp5pKMVdA0eZKQZqtTGGZIpcYI51h";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }


    // in database write in sql: GRANT ALL PRIVILEGES ON TABLE users TO pykerdb_user;
    // pykerdb_user now has permission to write to the users table.
}
