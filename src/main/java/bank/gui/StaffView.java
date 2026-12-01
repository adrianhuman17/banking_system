package bank.gui;

import bank.controller.LoginController;
import bank.controller.StaffController;
import bank.model.Customer;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class StaffView {

    public static Parent create() {
        StaffController controller = new StaffController();
        LoginController login = new LoginController();

        Label welcome = new Label("Staff: " + login.getCurrentUserName());
        welcome.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        Button logout = new Button("Logout");
        logout.setOnAction(e -> {
            login.logout();
            SceneManager.show(LoginView.create());
        });
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(10, welcome, spacer, logout);
        top.setPadding(new Insets(10));

        TabPane tabs = new TabPane(
                individualTab(controller),
                companyTab(controller),
                openAccountTab(controller),
                interestTab(controller),
                sampleDataTab(controller));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(tabs);
        return root;
    }

    private static Tab individualTab(StaffController controller) {
        TextField first = new TextField();
        TextField surname = new TextField();
        TextField address = new TextField();
        TextField omang = new TextField();
        TextField username = new TextField();
        PasswordField password = new PasswordField();
        TextField employer = new TextField();
        TextField employerAddress = new TextField();
        employer.setPromptText("Needed for a Cheque account");
        employerAddress.setPromptText("Needed for a Cheque account");
        Label message = GuiUtil.newMessage();

        Button register = new Button("Register customer");
        register.setOnAction(e -> {
            try {
                String id = controller.registerIndividual(first.getText(), surname.getText(),
                        address.getText(), omang.getText(), username.getText(), password.getText(),
                        employer.getText(), employerAddress.getText());
                GuiUtil.showOk(message, "Customer registered. Customer ID: " + id);
                GuiUtil.clear(first, surname, address, omang, username, password, employer, employerAddress);
            } catch (RuntimeException ex) {
                GuiUtil.showError(message, ex.getMessage());
            }
        });

        GridPane form = GuiUtil.newForm();
        GuiUtil.addRow(form, 0, "First name", first);
        GuiUtil.addRow(form, 1, "Surname", surname);
        GuiUtil.addRow(form, 2, "Address", address);
        GuiUtil.addRow(form, 3, "Omang number", omang);
        GuiUtil.addRow(form, 4, "Username", username);
        GuiUtil.addRow(form, 5, "Password", password);
        GuiUtil.addRow(form, 6, "Employer name", employer);
        GuiUtil.addRow(form, 7, "Employer address", employerAddress);
        form.add(register, 1, 8);
        form.add(message, 1, 9);
        return new Tab("Register Individual", form);
    }

    private static Tab companyTab(StaffController controller) {
        TextField name = new TextField();
        TextField regNumber = new TextField();
        TextField address = new TextField();
        TextField contact = new TextField();
        TextField username = new TextField();
        PasswordField password = new PasswordField();
        Label message = GuiUtil.newMessage();

        Button register = new Button("Register company");
        register.setOnAction(e -> {
            try {
                String id = controller.registerCompany(name.getText(), regNumber.getText(),
                        address.getText(), contact.getText(), username.getText(), password.getText());
                GuiUtil.showOk(message, "Company registered. Customer ID: " + id);
                GuiUtil.clear(name, regNumber, address, contact, username, password);
            } catch (RuntimeException ex) {
                GuiUtil.showError(message, ex.getMessage());
            }
        });

        GridPane form = GuiUtil.newForm();
        GuiUtil.addRow(form, 0, "Company name", name);
        GuiUtil.addRow(form, 1, "Registration no.", regNumber);
        GuiUtil.addRow(form, 2, "Address", address);
        GuiUtil.addRow(form, 3, "Contact person", contact);
        GuiUtil.addRow(form, 4, "Username", username);
        GuiUtil.addRow(form, 5, "Password", password);
        form.add(register, 1, 6);
        form.add(message, 1, 7);
        return new Tab("Register Company", form);
    }

    private static Tab openAccountTab(StaffController controller) {
        ComboBox<Customer> customerBox = new ComboBox<>();
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("SAVINGS", "INVESTMENT", "CHEQUE");
        typeBox.setValue("SAVINGS");
        TextField deposit = new TextField();
        deposit.setPromptText("Investment needs at least BWP500");
        Label message = GuiUtil.newMessage();

        Button open = new Button("Open account");
        open.setOnAction(e -> {
            try {
                String number = controller.openAccount(customerBox.getValue(), typeBox.getValue(),
                        deposit.getText());
                GuiUtil.showOk(message, "Account opened. Account number: " + number);
                deposit.clear();
            } catch (RuntimeException ex) {
                GuiUtil.showError(message, ex.getMessage());
            }
        });

        GridPane form = GuiUtil.newForm();
        GuiUtil.addRow(form, 0, "Customer", customerBox);
        GuiUtil.addRow(form, 1, "Account type", typeBox);
        GuiUtil.addRow(form, 2, "Initial deposit (BWP)", deposit);
        form.add(open, 1, 3);
        form.add(message, 1, 4);

        Tab tab = new Tab("Open Account", form);
        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected()) {
                customerBox.getItems().setAll(controller.getCustomers());
            }
        });
        return tab;
    }

    private static Tab interestTab(StaffController controller) {
                Label info = new Label("Interest is paid automatically at the start of each month. "
                + "Savings pays 0.05% monthly, Investment pays 5% monthly.");
        Button pay = new Button("Run month-end interest now (for demonstration)");
        Label message = GuiUtil.newMessage();

        pay.setOnAction(e -> {
            try {
                int count = controller.payInterestToAll();
                GuiUtil.showOk(message, "Interest processed for " + count + " account(s).");
            } catch (RuntimeException ex) {
                GuiUtil.showError(message, ex.getMessage());
            }
        });

        VBox box = new VBox(15, info, pay, message);
        box.setPadding(new Insets(20));
        return new Tab("Pay Interest", box);
    }
        private static Tab sampleDataTab(StaffController controller) {
        Label info = new Label("Adds 10 sample customers (7 individuals and 3 companies) with accounts.\n"
                + "Sample logins: sample1 to sample10, password pass123.");
        Button insert = new Button("Insert 10 sample customers");
        Label message = GuiUtil.newMessage();

        insert.setOnAction(e -> {
            try {
                int count = controller.insertSampleData();
                GuiUtil.showOk(message, count + " sample customers inserted.");
            } catch (RuntimeException ex) {
                GuiUtil.showError(message, ex.getMessage());
            }
        });

        VBox box = new VBox(15, info, insert, message);
        box.setPadding(new Insets(20));
        return new Tab("Sample Data", box);
    }
}