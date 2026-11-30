package bank.controller;

import bank.model.Account;
import bank.model.Bank;
import bank.model.BankStaff;
import bank.model.ChequeAccount;
import bank.model.CompanyCustomer;
import bank.model.Customer;
import bank.model.IndividualCustomer;
import bank.model.InvestmentAccount;
import bank.model.SavingsAccount;
import java.util.ArrayList;
import java.util.List;

public class StaffController {

    private BankStaff staff() {
        BankStaff s = AppContext.getCurrentStaff();
        if (s == null) {
            throw new IllegalStateException("No staff member is logged in");
        }
        return s;
    }

    public String registerIndividual(String first, String surname, String address, String omang,
                                     String username, String password,
                                     String employer, String employerAddress) {
        Bank bank = AppContext.getBank();
        IndividualCustomer c = new IndividualCustomer(bank.nextCustomerId(),
                InputUtil.text(first), InputUtil.text(surname), InputUtil.text(address),
                InputUtil.text(omang), InputUtil.text(username), password);
        if (!InputUtil.isBlank(employer) || !InputUtil.isBlank(employerAddress)) {
            c.setEmployer(InputUtil.text(employer), InputUtil.text(employerAddress));
        }
        staff().registerCustomer(c);
        bank.addCustomer(c);
        return c.getCustomerId();
    }

    public String registerCompany(String companyName, String regNumber, String address,
                                  String contactPerson, String username, String password) {
        Bank bank = AppContext.getBank();
        CompanyCustomer c = new CompanyCustomer(bank.nextCustomerId(),
                InputUtil.text(companyName), InputUtil.text(regNumber), InputUtil.text(address),
                InputUtil.text(contactPerson), InputUtil.text(username), password);
        staff().registerCustomer(c);
        bank.addCustomer(c);
        return c.getCustomerId();
    }

    public List<Customer> getCustomers() {
        return new ArrayList<>(AppContext.getBank().getCustomers());
    }

    public String openAccount(Customer customer, String type, String depositText) {
        if (customer == null) {
            throw new IllegalArgumentException("Please select a customer");
        }
        if (type == null) {
            throw new IllegalArgumentException("Please select an account type");
        }
        double initial = InputUtil.parseMoney(depositText, true);
        String number = AppContext.getBank().nextAccountNumber();

        Account account = switch (type) {
            case "SAVINGS" -> new SavingsAccount(number, Bank.BRANCH);
            case "CHEQUE" -> new ChequeAccount(number, Bank.BRANCH);
            case "INVESTMENT" -> new InvestmentAccount(number, Bank.BRANCH, initial);
            default -> throw new IllegalArgumentException("Unknown account type");
        };

        staff().openAccount(customer, account);
        if (!type.equals("INVESTMENT") && initial > 0) {
            account.deposit(initial, "Opening deposit");
        }
        return number;
    }

        public int payInterestToAll() {
        return new InterestController().payToAllAccounts();
    }
}