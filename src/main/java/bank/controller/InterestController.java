package bank.controller;

import bank.model.Account;
import bank.model.Bank;
import bank.model.Customer;
import bank.model.InterestBearing;
import java.time.YearMonth;

public class InterestController {

    public int payInterestIfDue() {
        Bank bank = AppContext.getBank();
        YearMonth now = YearMonth.now();
        int count = 0;
        while (bank.getLastInterestMonth().isBefore(now)) {
            bank.setLastInterestMonth(bank.getLastInterestMonth().plusMonths(1));
            count += payToAllAccounts();
        }
        return count;
    }

    public int payToAllAccounts() {
        int count = 0;
        for (Customer c : AppContext.getBank().getCustomers()) {
            for (Account a : c.getAccounts()) {
                if (a instanceof InterestBearing ib) {
                    ib.payInterest();
                    count++;
                }
            }
        }
        return count;
    }
}