package bank.model;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Bank {
    public static final String BRANCH = "Gaborone Main";

    private final List<Customer> customers = new ArrayList<>();
    private final List<BankStaff> staff = new ArrayList<>();
    private int customerCounter = 0;
    private int accountCounter = 1000;
    private YearMonth lastInterestMonth = YearMonth.now();

    public void addStaff(BankStaff s) {
        staff.add(s);
    }

    public void addCustomer(Customer c) {
        if (findCustomerByUsername(c.getUsername()) != null) {
            throw new IllegalStateException("Username is already taken");
        }
        customers.add(c);
    }

    public void removeCustomer(Customer c) {
        customers.remove(c);
    }

    public Customer findCustomerByUsername(String username) {
        for (Customer c : customers) {
            if (c.getUsername().equals(username)) {
                return c;
            }
        }
        return null;
    }

    public BankStaff findStaffByUsername(String username) {
        for (BankStaff s : staff) {
            if (s.getUsername().equals(username)) {
                return s;
            }
        }
        return null;
    }

    public List<Customer> getCustomers() {
        return Collections.unmodifiableList(customers);
    }

    public String nextCustomerId() {
        customerCounter++;
        return String.format("C%03d", customerCounter);
    }

    public String nextAccountNumber() {
        accountCounter++;
        return "ACC" + accountCounter;
    }

    public void syncCounters() {
        for (Customer c : customers) {
            customerCounter = Math.max(customerCounter, numberIn(c.getCustomerId()));
            for (Account a : c.getAccounts()) {
                accountCounter = Math.max(accountCounter, numberIn(a.getAccountNumber()));
            }
        }
    }

    private static int numberIn(String id) {
        String digits = id.replaceAll("\\D", "");
        return digits.isEmpty() ? 0 : Integer.parseInt(digits);
    }

    public YearMonth getLastInterestMonth() {
        return lastInterestMonth;
    }

    public void setLastInterestMonth(YearMonth month) {
        this.lastInterestMonth = month;
    }
}