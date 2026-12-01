package bank.dao;

import bank.model.Account;
import bank.model.Transaction;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void insert(Connection conn, String accountNumber, Transaction t) throws SQLException {
        String sql = "INSERT INTO transactions (transaction_id, account_number, tx_type, amount, "
                + "description, created_at) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getTransactionId());
            ps.setString(2, accountNumber);
            ps.setString(3, t.getType());
            ps.setBigDecimal(4, Database.money(t.getAmount()));
            ps.setString(5, t.getDescription());
            ps.setTimestamp(6, Timestamp.valueOf(t.getDate()));
            ps.executeUpdate();
        }
    }

    public void insertNew(Connection conn, Account account) throws SQLException {
        int saved = countForAccount(conn, account.getAccountNumber());
        List<Transaction> all = account.getTransactions();
        for (int i = saved; i < all.size(); i++) {
            insert(conn, account.getAccountNumber(), all.get(i));
        }
    }

    public int countForAccount(Connection conn, String accountNumber) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM transactions WHERE account_number = ?")) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public List<Transaction> findByAccount(Connection conn, String accountNumber) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM transactions WHERE account_number = ? ORDER BY created_at, transaction_id")) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(
                            rs.getString("transaction_id"),
                            rs.getString("tx_type"),
                            rs.getBigDecimal("amount").doubleValue(),
                            rs.getString("description"),
                            rs.getTimestamp("created_at").toLocalDateTime()));
                }
            }
        }
        return list;
    }
}