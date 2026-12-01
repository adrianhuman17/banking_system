package bank.dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {
    private static String url = "jdbc:h2:./data/banking";

    private Database() { }

    public static void useUrl(String newUrl) {
        url = newUrl;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    public static BigDecimal money(double amount) {
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
    }

    public static void createSchema() {
        String[] statements = {
            """
            CREATE TABLE IF NOT EXISTS staff (
                staff_id VARCHAR(20) PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                username VARCHAR(50) NOT NULL UNIQUE,
                password_hash VARCHAR(100) NOT NULL
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS customers (
                customer_id VARCHAR(20) PRIMARY KEY,
                customer_type VARCHAR(20) NOT NULL,
                address VARCHAR(200) NOT NULL,
                username VARCHAR(50) NOT NULL UNIQUE,
                password_hash VARCHAR(100) NOT NULL,
                first_name VARCHAR(100),
                surname VARCHAR(100),
                omang_number VARCHAR(30),
                employer_name VARCHAR(100),
                employer_address VARCHAR(200),
                company_name VARCHAR(100),
                registration_number VARCHAR(50),
                contact_person VARCHAR(100)
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS accounts (
                account_number VARCHAR(20) PRIMARY KEY,
                customer_id VARCHAR(20) NOT NULL,
                account_type VARCHAR(20) NOT NULL,
                branch VARCHAR(100) NOT NULL,
                balance DECIMAL(15,2) NOT NULL,
                FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS transactions (
                transaction_id VARCHAR(20) PRIMARY KEY,
                account_number VARCHAR(20) NOT NULL,
                tx_type VARCHAR(20) NOT NULL,
                amount DECIMAL(15,2) NOT NULL,
                description VARCHAR(200),
                created_at TIMESTAMP NOT NULL,
                FOREIGN KEY (account_number) REFERENCES accounts(account_number)
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS settings (
                setting_key VARCHAR(50) PRIMARY KEY,
                setting_value VARCHAR(100) NOT NULL
            )
            """
        };
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            for (String sql : statements) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not set up the database: " + e.getMessage(), e);
        }
    }
}