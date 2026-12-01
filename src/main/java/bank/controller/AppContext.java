package bank.controller;

import bank.dao.BankRepository;
import bank.dao.Database;
import bank.model.Bank;
import bank.model.BankStaff;
import bank.model.Customer;

public final class AppContext {
    private static final BankRepository REPOSITORY = new BankRepository();
    private static Bank bank = new Bank();
    private static Customer currentCustomer;
    private static BankStaff currentStaff;

    private AppContext() { }

    public static void initialise() {
        Database.createSchema();
        bank = new Bank();
        REPOSITORY.load(bank);
        if (bank.findStaffByUsername("admin") == null) {
            BankStaff admin = new BankStaff("S001", "Administrator", "admin", "admin123");
            REPOSITORY.saveStaff(admin);
            bank.addStaff(admin);
        }
        clear();
    }

    public static Bank getBank() { return bank; }
    public static BankRepository getRepository() { return REPOSITORY; }
    public static Customer getCurrentCustomer() { return currentCustomer; }
    public static BankStaff getCurrentStaff() { return currentStaff; }
    public static void setCurrentCustomer(Customer c) { currentCustomer = c; }
    public static void setCurrentStaff(BankStaff s) { currentStaff = s; }

    public static void clear() {
        currentCustomer = null;
        currentStaff = null;
    }
}