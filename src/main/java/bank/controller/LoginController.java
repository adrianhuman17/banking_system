package bank.controller;

import bank.model.BankStaff;
import bank.model.Customer;

public class LoginController {

public void loginCustomer(String username, String password) {
checkFilled(username, password);
Customer c = AppContext.getBank().findCustomerByUsername(InputUtil.text(username));
if (c == null || !c.login(password)) {
throw new IllegalArgumentException("Invalid username or password");
}
AppContext.setCurrentCustomer(c);
}

public void loginStaff(String username, String password) {
checkFilled(username, password);
BankStaff s = AppContext.getBank().findStaffByUsername(InputUtil.text(username));
if (s == null || !s.login(password)) {
throw new IllegalArgumentException("Invalid username or password");
}
AppContext.setCurrentStaff(s);
}

public void logout() {
AppContext.clear();
}

public String getCurrentUserName() {
if (AppContext.getCurrentStaff() != null) {
return AppContext.getCurrentStaff().getName();
}
if (AppContext.getCurrentCustomer() != null) {
return AppContext.getCurrentCustomer().toString();
}
return "";
}

private void checkFilled(String username, String password) {
if (InputUtil.isBlank(username) || InputUtil.isBlank(password)) {
throw new IllegalArgumentException("Please enter both username and password.");
}
}
}