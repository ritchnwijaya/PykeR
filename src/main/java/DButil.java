import java.sql.Connection;
import java.sql.DriverManager;

public class DButil {
    private static final String URL = "jdbc:postgresql://pykerdb_user:R9SWYz68hZpBh0Kkm9oniQHLVNMI34Wf@dpg-d0seqmqdbo4c73f0ugr0-a/pykerdb";
    private static final String USER = "pykerdb_user";
    private static final String PASSWORD = "R9SWYz68hZpBh0Kkm9oniQHLVNMI34Wf";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
