package dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class DButil {
    // the template for this is: "jdbc:postgresql://<host>:<port>/<database>" ,  ?sslmode=require (worked without it too but should be included) is for encryption/decryption overhead on every connection
    private static final String URL = "jdbc:postgresql://dpg-d0seqmqdbo4c73f0ugr0-a.oregon-postgres.render.com:5432/pykerdb?sslmode=require";
    private static final String USER = "pykerdb_user";
    private static final String PASSWORD = "R9SWYz68hZpBh0Kkm9oniQHLVNMI34Wf";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }


    // in database write in sql: GRANT ALL PRIVILEGES ON TABLE users TO pykerdb_user;
    // pykerdb_user now has permission to write to the users table.
}
