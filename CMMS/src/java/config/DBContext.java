package config;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBContext {

    private static final String URL =
        "jdbc:sqlserver://localhost\\SQLEXPRESS:1433;databaseName=CMMS_DB;encrypt=true;trustServerCertificate=true";

    private static final String USER = "sa";
    private static final String PASSWORD = "123";

    public Connection getConnection() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            throw new RuntimeException("Database connection failed", e);
        }
    }
}
