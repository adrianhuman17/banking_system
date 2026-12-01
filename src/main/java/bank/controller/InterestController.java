package bank.controller;

import bank.model.Account;
import bank.model.Bank;
import bank.model.Customer;
import bank.model.InterestBearing;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class InterestController {

    public int payInterestIfDue() {
        Bank bank = AppContext.getBank();
        YearMonth now = YearMonth.now();
        YearMonth last = bank.getLastInterestMonth();
        if (!last.isBefore(now)) {
            return 0;
        }
        List<Account> accounts = interestAccounts();
        List<AccountSnapshot> before = AccountSnapshot.takeAll(accounts);
        try {
            YearMonth month = last;
            while (month.isBefore(now)) {
                month = month.plusMonths(1);
                payOnce(accounts);
            }
            AppContext.getRepository().saveInterestRun(accounts, now);
            bank.setLastInterestMonth(now);
            return accounts.size();
        } catch (RuntimeException e) {
            AccountSnapshot.restoreAll(before);
            throw e;
        }
    }

    public int payToAllAccounts() {
        List<Account> accounts = interestAccounts();
        List<AccountSnapshot> before = AccountSnapshot.takeAll(accounts);
        try {
            payOnce(accounts);
            AppContext.getRepository().saveInterestRun(accounts, AppContext.getBank().getLastInterestMonth());
            return accounts.size();
        } catch (RuntimeException e) {
            AccountSnapshot.restoreAll(before);
            throw e;
        }
    }

    private List<Account> interestAccounts() {
        List<Account> list = new ArrayList<>();
        for (Customer c : AppContext.getBank().getCustomers()) {
            for (Account a : c.getAccounts()) {
                if (a instanceof InterestBearing) {
                    list.add(a);
                }
            }
        }
        return list;
    }

    private void payOnce(List<Account> accounts) {
        for (Account a : accounts) {
            ((InterestBearing) a).payInterest();
        }
    }
}