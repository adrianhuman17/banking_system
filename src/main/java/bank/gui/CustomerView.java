package bank.gui;

import bank.controller.AccountController;
import bank.controller.LoginController;
import bank.model.Account;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class CustomerView {

    public static Parent create() {
        AccountController controller = new AccountController();
        LoginController login = new LoginController();

        Label welcome = new Label("Welcome, " + login.getCurrentUserName());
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

        TableView<Account> table = new TableView<>();
        TableColumn<Account, String> numberCol = new TableColumn<>("Account No");
        numberCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAccountNumber()));
        numberCol.setPrefWidth(150);
        TableColumn<Account, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAccountType()));
        typeCol.setPrefWidth(150);
        TableColumn<Account, String> branchCol = new TableColumn<>("Branch");
        branchCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBranch()));
        branchCol.setPrefWidth(200);
        TableColumn<Account, String> balanceCol = new TableColumn<>("Balance");
        balanceCol.setCellValueFactory(c ->
                new SimpleStringProperty(String.format("BWP %.2f", c.getValue().getBalance())));
        balanceCol.setPrefWidth(150);
        table.getColumns().add(numberCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(branchCol);
        table.getColumns().add(balanceCol);
        table.setPrefHeight(200);

        ListView<String> transactions = new ListView<>();
        transactions.setStyle("-fx-font-family: monospace;");
        VBox.setVgrow(transactions, Priority.ALWAYS);

        TextField amount = new TextField();
        amount.setPromptText("Amount in BWP");
        Button deposit = new Button("Deposit");
        Button withdraw = new Button("Withdraw");
        Label message = GuiUtil.newMessage();

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) ->
                transactions.getItems().setAll(controller.getTransactionLines(newValue)));

        Runnable reload = () -> {
            int index = table.getSelectionModel().getSelectedIndex();
            table.getItems().setAll(controller.getMyAccounts());
            table.refresh();
            if (index >= 0) {
                table.getSelectionModel().select(index);
            }
            transactions.getItems().setAll(
                    controller.getTransactionLines(table.getSelectionModel().getSelectedItem()));
        };

        deposit.setOnAction(e -> {
            try {
                controller.deposit(table.getSelectionModel().getSelectedItem(), amount.getText());
                amount.clear();
                reload.run();
                GuiUtil.showOk(message, "Deposit successful.");
            } catch (RuntimeException ex) {
                GuiUtil.showError(message, ex.getMessage());
            }
        });

        withdraw.setOnAction(e -> {
            try {
                controller.withdraw(table.getSelectionModel().getSelectedItem(), amount.getText());
                amount.clear();
                reload.run();
                GuiUtil.showOk(message, "Withdrawal successful.");
            } catch (RuntimeException ex) {
                GuiUtil.showError(message, ex.getMessage());
            }
        });

        reload.run();

        HBox actions = new HBox(10, amount, deposit, withdraw);
        VBox center = new VBox(10,
                new Label("My accounts (click one to select it)"), table,
                actions, message,
                new Label("Transactions for the selected account"), transactions);
        center.setPadding(new Insets(15));

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(center);
        return root;
    }
}