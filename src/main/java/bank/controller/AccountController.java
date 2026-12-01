package bank.controller;

import bank.model.Account;
import bank.model.Customer;
import bank.model.Transaction;
import java.util.ArrayList;
import java.util.List;

public class AccountController {

    public List<Account> getMyAccounts() {
        Customer c = AppContext.getCurrentCustomer();
        if (c == null) {
            throw new IllegalStateException("No customer is logged in");
        }
        return new ArrayList<>(c.getAccounts());
    }

    public void deposit(Account account, String amountText) {
        requireAccount(account);
        double amount = InputUtil.parseMoney(amountText, false);
        apply(account, () -> account.deposit(amount));
    }

    public void withdraw(Account account, String amountText) {
        requireAccount(account);
        double amount = InputUtil.parseMoney(amountText, false);
        apply(account, () -> account.withdraw(amount));
    }

    public List<String> getTransactionLines(Account account) {
        List<String> lines = new ArrayList<>();
        if (account != null) {
            for (Transaction t : account.getTransactions()) {
                lines.add(t.toString());
            }
        }
        return lines;
    }

    private void apply(Account account, Runnable operation) {
        AccountSnapshot before = AccountSnapshot.of(account);
        try {
            operation.run();
            AppContext.getRepository().saveAccountChange(account);
        } catch (RuntimeException e) {
            before.restore();
            throw e;
        }
    }

    private void requireAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Please select an account first");
        }
    }
}