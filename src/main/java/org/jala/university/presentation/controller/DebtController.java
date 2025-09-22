package org.jala.university.presentation.controller;

import java.util.List;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.ProviderDto;
import org.jala.university.application.service.DebtService;
import org.jala.university.application.service.ProviderService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.application.dto.DebtDto;
import javafx.scene.control.*;
import org.springframework.stereotype.Component;

@Component
public class DebtController extends BaseController {

    private final DebtService debtService = ServiceFactoryExternalPayment.debtService();
    private final ProviderService providerService = ServiceFactoryExternalPayment.providerService();

    @FXML
    private final BooleanProperty hasResults = new SimpleBooleanProperty(false);

    @FXML
    private RadioButton contractRadio;

    @FXML
    private RadioButton nitRadio;

    @FXML
    private RadioButton customerCodeRadio;

    @FXML
    private Label searchLabel;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> serviceComboBox;

    @FXML
    private Label contractNumberLabel;


    @FXML
    private Label dueDateLabel;

    @FXML
    private Label amountLabel;

    @FXML
    private ToggleGroup searchType;

    @FXML
    public final void initialize() {
        searchType = new ToggleGroup();
        contractRadio.setToggleGroup(searchType);
        nitRadio.setToggleGroup(searchType);
        customerCodeRadio.setToggleGroup(searchType);

        // Add listener to update search label based on selected search type
        searchType.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == contractRadio) {
                searchLabel.setText("Contract Number");
                searchField.setPromptText("Insert contract number:");
            } else if (newValue == nitRadio) {
                searchLabel.setText("NIT");
                searchField.setPromptText("Insert NIT:");
            } else if (newValue == customerCodeRadio) {
                searchLabel.setText("Client code");
                searchField.setPromptText("Insert client code:");
            }
        });

        List<String> providerNames = providerService.getProviders()
                .stream()
                .map(ProviderDto::getName)
                .toList();

        serviceComboBox.getItems().addAll(providerNames);
    }

    @FXML
    private void handleSearch() {
        String searchValue = searchField.getText();
        if (searchValue == null || searchValue.trim().isEmpty()) {
            showError("Please insert something to search");
            return;
        }

        List<DebtDto> debts;

        if (contractRadio.isSelected()) {
            debts = debtService.findByContractNumber(searchValue);
        } else if (nitRadio.isSelected()) {
            debts = debtService.findByNit(searchValue);
        } else {
            debts = debtService.findByCustomerCode(searchValue);
        }

        if (debts.isEmpty()) {
            showError("Couldn't find debts.");
            return;
        }

        debts.forEach(this::displayDebtInformation);
    }

    private void displayDebtInformation(DebtDto debt) {
        contractNumberLabel.setText(debt.getContractNumber());
        dueDateLabel.setText(debt.getDueDate().toString());
        amountLabel.setText(String.format("%.2f BOB", debt.getAmount()));
        hasResults.set(true);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleBankAccount() {
        showPaymentConfirmation("Bank Account");
    }

    @FXML
    private void handleCreditCard() {
        showPaymentConfirmation("Credit/Debit Card");
    }

    @FXML
    private void handleQR() {
        showPaymentConfirmation("Pay with QR");
    }

    private void showPaymentConfirmation(String paymentMethod) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Payment confirmation");
        alert.setHeaderText(null);
        alert.setContentText("You've selected to pay with " + paymentMethod
                + ". This function will be implemented soon.");
    }
}
