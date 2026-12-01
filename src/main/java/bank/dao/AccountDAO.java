package bank.dao;

import bank.model.Account;
import bank.model.ChequeAccount;
import bank.model.InvestmentAccount;
import bank.model.SavingsAccount;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public void insert(Connection conn, String customerId, Account a) throws SQLException {
        String sql = "INSERT INTO accounts (account_number, customer_id, account_type, branch, balance) "
                + "VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getAccountNumber());
            ps.setString(2, customerId);
            ps.setString(3, a.getAccountType());
            ps.setString(4, a.getBranch());
            ps.setBigDecimal(5, Database.money(a.getBalance()));
            ps.executeUpdate();
        }
    }

    public List<Account> findByCustomer(Connection conn, String customerId) throws SQLException {
        List<Account> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM accounts WHERE customer_id = ? ORDER BY account_number")) {
            ps.setString(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(read(rs));
                }
            }
        }
        return list;
    }

    public Account findByNumber(Connection conn, String accountNumber) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM accounts WHERE account_number = ?")) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? read(rs) : null;
            }
        }
    }

    public void updateBalance(Connection conn, Account a) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE accounts SET balance = ? WHERE account_number = ?")) {
            ps.setBigDecimal(1, Database.money(a.getBalance()));
            ps.setString(2, a.getAccountNumber());
            ps.executeUpdate();
        }
    }

    public void delete(Connection conn, String accountNumber) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM accounts WHERE account_number = ?")) {
            ps.setString(1, accountNumber);
            ps.executeUpdate();
        }
    }

    private Account read(ResultSet rs) throws SQLException {
        String type = rs.getString("account_type");
        String number = rs.getString("account_number");
        String branch = rs.getString("branch");
        double balance = rs.getBigDecimal("balance").doubleValue();

        Account a = switch (type) {
            case "SAVINGS" -> new SavingsAccount(number, branch);
            case "CHEQUE" -> new ChequeAccount(number, branch);
            case "INVESTMENT" -> new InvestmentAccount(number, branch, InvestmentAccount.MIN_OPENING_DEPOSIT);
            default -> throw new SQLException("Unknown account type: " + type);
        };
        a.restoreState(balance, new ArrayList<>());
        return a;
    }
}