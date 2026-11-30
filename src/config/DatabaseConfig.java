package config;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConfig {
    private static final Properties dbProps = new Properties();

    static {
        try (FileInputStream input = new FileInputStream("db.properties")) {
            dbProps.load(input);
        } catch (IOException e) {
            System.err.println("Error: Could not find db.properties in project root.");
            throw new RuntimeException(e);
        }
    }

    public static Connection openConnection() throws SQLException {
        return DriverManager.getConnection(
            dbProps.getProperty("db.url"),
            dbProps.getProperty("db.username"),
            dbProps.getProperty("db.password")
        );
    }
}