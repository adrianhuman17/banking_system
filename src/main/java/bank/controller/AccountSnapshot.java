package bank.controller;

import bank.model.Account;
import bank.model.Transaction;
import java.util.ArrayList;
import java.util.List;

public record AccountSnapshot(Account account, double balance, List<Transaction> history) {

    public static AccountSnapshot of(Account account) {
        return new AccountSnapshot(account, account.getBalance(), new ArrayList<>(account.getTransactions()));
    }

    public static List<AccountSnapshot> takeAll(List<Account> accounts) {
        List<AccountSnapshot> list = new ArrayList<>();
        for (Account a : accounts) {
            list.add(of(a));
        }
        return list;
    }

    public void restore() {
        account.restoreState(balance, history);
    }

    public static void restoreAll(List<AccountSnapshot> snapshots) {
        for (AccountSnapshot s : snapshots) {
            s.restore();
        }
    }
}