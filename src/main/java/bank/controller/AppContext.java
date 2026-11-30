package bank.controller;

import bank.model.Bank;
import bank.model.BankStaff;
import bank.model.Customer;

public final class AppContext {
private static final Bank BANK = new Bank();
private static Customer currentCustomer;
private static BankStaff currentStaff;

static {
BANK.addStaff(new BankStaff("S001", "Administrator", "admin", "admin123"));
}

private AppContext() { }

public static Bank getBank() { return BANK; }
public static Customer getCurrentCustomer() { return currentCustomer; }
public static BankStaff getCurrentStaff() { return currentStaff; }
public static void setCurrentCustomer(Customer c) { currentCustomer = c; }
public static void setCurrentStaff(BankStaff s) { currentStaff = s; }

public static void clear() {
currentCustomer = null;
currentStaff = null;
}
}