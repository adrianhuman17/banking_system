package bank.dao;

import bank.model.Account;
import bank.model.Bank;
import bank.model.BankStaff;
import bank.model.Customer;
import bank.model.Transaction;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.List;

public class BankRepository {
    private static final String LAST_INTEREST = "last_interest_month";

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final StaffDAO staffDAO = new StaffDAO();
    private final SettingsDAO settingsDAO = new SettingsDAO();

    private interface Work {
        void run(Connection conn) throws SQLException;
    }

    private void inTransaction(Work work) {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                work.run(conn);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
    }

    public void load(Bank bank) {
        try (Connection conn = Database.getConnection()) {
            for (BankStaff s : staffDAO.findAll(conn)) {
                bank.addStaff(s);
            }
            int highestTransaction = 0;
            for (Customer c : customerDAO.findAll(conn)) {
                for (Account a : accountDAO.findByCustomer(conn, c.getCustomerId())) {
                    List<Transaction> history = transactionDAO.findByAccount(conn, a.getAccountNumber());
                    a.restoreState(a.getBalance(), history);
                    for (Transaction t : history) {
                        highestTransaction = Math.max(highestTransaction,
                                Integer.parseInt(t.getTransactionId().substring(1)));
                    }
                    c.addAccount(a);
                }
                bank.addCustomer(c);
            }
            Transaction.syncCounter(highestTransaction);
            bank.syncCounters();

            String month = settingsDAO.get(conn, LAST_INTEREST);
            if (month == null) {
                settingsDAO.set(conn, LAST_INTEREST, bank.getLastInterestMonth().toString());
            } else {
                bank.setLastInterestMonth(YearMonth.parse(month));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load data: " + e.getMessage(), e);
        }
    }

    public void saveStaff(BankStaff staff) {
        inTransaction(conn -> staffDAO.insert(conn, staff));
    }

    public void saveCustomer(Customer customer) {
        inTransaction(conn -> customerDAO.insert(conn, customer));
    }

    public void saveNewAccount(Customer customer, Account account) {
        inTransaction(conn -> {
            accountDAO.insert(conn, customer.getCustomerId(), account);
            transactionDAO.insertNew(conn, account);
        });
    }

    public void saveAccountChange(Account account) {
        inTransaction(conn -> {
            accountDAO.updateBalance(conn, account);
            transactionDAO.insertNew(conn, account);
        });
    }

    public void saveInterestRun(List<Account> accounts, YearMonth lastInterestMonth) {
        inTransaction(conn -> {
            for (Account a : accounts) {
                accountDAO.updateBalance(conn, a);
                transactionDAO.insertNew(conn, a);
            }
            settingsDAO.set(conn, LAST_INTEREST, lastInterestMonth.toString());
        });
    }
}