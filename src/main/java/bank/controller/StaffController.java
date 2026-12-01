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
        saveNewCustomer(c);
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
        saveNewCustomer(c);
        return c.getCustomerId();
    }

    private void saveNewCustomer(Customer c) {
        try {
            AppContext.getRepository().saveCustomer(c);
        } catch (RuntimeException e) {
            AppContext.getBank().removeCustomer(c);
            throw e;
        }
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
        try {
            AppContext.getRepository().saveNewAccount(customer, account);
        } catch (RuntimeException e) {
            customer.removeAccount(account);
            throw e;
        }
        return number;
    }

    public int payInterestToAll() {
        return new InterestController().payToAllAccounts();
    }

    public int insertSampleData() {
        if (AppContext.getBank().findCustomerByUsername("sample1") != null) {
            throw new IllegalStateException("The sample data has already been inserted");
        }
        String[][] people = {
            {"Thabo", "Mokoena", "Plot 101, Gaborone", "101111111", "Kgalagadi Foods", "Broadhurst, Gaborone"},
            {"Neo", "Kgosi", "Block 8, Francistown", "102222222", "Okavango Mining", "Main Mall, Gaborone"},
            {"Lorato", "Seretse", "Plot 22, Maun", "103333333", "Delta Logistics", "Fairgrounds, Gaborone"},
            {"Kabelo", "Molefe", "Block 5, Palapye", "104444444", "Savanna Power", "Extension 2, Gaborone"},
            {"Boitumelo", "Tau", "Plot 77, Lobatse", "105555555", "Tswana Retail", "Industrial, Gaborone"},
            {"Tumelo", "Ndlovu", "Block 3, Kasane", "106666666", "Chobe Telecom", "Plot 50, Gaborone"},
            {"Masego", "Phiri", "Plot 9, Serowe", "107777777", "Morula Insurance", "CBD, Gaborone"}
        };
        String[][] companies = {
            {"Kalahari Traders (Pty) Ltd", "BW00001234", "Plot 55, Gaborone", "Mpho Dube"},
            {"Okavango Tours", "BW00005678", "Block 2, Maun", "Tebogo Sithole"},
            {"Tswana Builders", "BW00009012", "Plot 301, Francistown", "Gorata Mmusi"}
        };

        int number = 0;
        for (int i = 0; i < people.length; i++) {
            number++;
            String user = "sample" + number;
            String[] p = people[i];
            registerIndividual(p[0], p[1], p[2], p[3], user, "pass123", p[4], p[5]);
            Customer c = AppContext.getBank().findCustomerByUsername(user);
            openAccount(c, "SAVINGS", String.valueOf(1000 + i * 250));
            openAccount(c, "INVESTMENT", String.valueOf(500 + i * 100));
            if (i % 2 == 0) {
                openAccount(c, "CHEQUE", String.valueOf(2000 + i * 300));
            }
        }
        for (int i = 0; i < companies.length; i++) {
            number++;
            String user = "sample" + number;
            String[] co = companies[i];
            registerCompany(co[0], co[1], co[2], co[3], user, "pass123");
            Customer c = AppContext.getBank().findCustomerByUsername(user);
            openAccount(c, "SAVINGS", String.valueOf(5000 + i * 1000));
            openAccount(c, "INVESTMENT", String.valueOf(10000 + i * 2500));
        }
        return number;
    }
}