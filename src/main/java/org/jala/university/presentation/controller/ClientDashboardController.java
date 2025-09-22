package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import org.jala.university.application.dto.AccountDto;
import org.jala.university.application.dto.PaymentHistoryDto;
import org.jala.university.application.dto.ProviderDto;
import org.jala.university.application.dto.ServiceDto;
import org.jala.university.application.service.PaymentHistoryService;
import org.jala.university.application.service.PaymentHistoryServiceImpl;
import org.jala.university.application.service.ProviderService;
import org.jala.university.application.service.ServiceService;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.presentation.util.AlertHelper;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;

/**
 * Controller for the client dashboard.
 */
public final class ClientDashboardController implements Initializable {

    // Labels for balance, account number, currency
    @FXML
    private Label balanceAmountText;
    @FXML
    private Label accountNumberText;
    @FXML
    private Label currencyText;

    // TableView and its columns for payment history
    @FXML
    private TableView<PaymentHistoryRow> paymentsTable;
    @FXML
    private TableColumn<PaymentHistoryRow, String> paymentDateColumn;
    @FXML
    private TableColumn<PaymentHistoryRow, String> providerColumn;
    @FXML
    private TableColumn<PaymentHistoryRow, String> serviceColumn;
    @FXML
    private TableColumn<PaymentHistoryRow, String> amountColumn;
    @FXML
    private TableColumn<PaymentHistoryRow, String> currencyColumn;
    @FXML
    private TableColumn<PaymentHistoryRow, String> statusColumn;

    private AccountDto account;
    private boolean isBalanceHidden = false;
    private String fullBalanceText = "";

    private final PaymentHistoryService historyService    = new PaymentHistoryServiceImpl();
    private final ProviderService      providerService   = ServiceFactoryExternalPayment.providerService();
    private final ServiceService       serviceService    = ServiceFactoryExternalPayment.serviceService();
    private final DateTimeFormatter    dateFormatter     = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Initializes the dashboard by setting up the table columns.
     * @param location  the location of the FXML resource
     * @param resources the resource bundle for localization
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        paymentDateColumn.setCellValueFactory(cell -> cell.getValue().paymentDateFormattedProperty());
        providerColumn.setCellValueFactory(cell -> cell.getValue().providerNameProperty());
        serviceColumn.setCellValueFactory(cell -> cell.getValue().serviceNameProperty());
        amountColumn.setCellValueFactory(cell -> cell.getValue().amountProperty());
        currencyColumn.setCellValueFactory(cell -> cell.getValue().currencyProperty());
        statusColumn.setCellValueFactory(cell -> cell.getValue().statusProperty());

        paymentsTable.setItems(FXCollections.observableArrayList());

        if (balanceAmountText != null) {
            balanceAmountText.setText(fullBalanceText);
        } else {
            System.err.println("Error: balanceAmountText is not initialized.");
        }
    }

    /**
     * Sets the client's account on the dashboard, updates labels, and loads payment history.
     * @param account the account associated with the authenticated client; may be null
     */
    public void setAccount(AccountDto account) {
        this.account = account;

        if (account != null) {
            fullBalanceText = account.getCurrency().getSymbol() + String.format("%.2f", account.getBalance());
            balanceAmountText.setText(fullBalanceText);
            accountNumberText.setText("Account: " + account.getAccountNumber());
            currencyText.setText("Currency: " + account.getCurrency().getName());
            isBalanceHidden = false;

            loadPaymentHistoryForAccount(account);
        } else {
            fullBalanceText = "";
            balanceAmountText.setText("0.00");
            accountNumberText.setText("Account: -");
            currencyText.setText("Currency: -");
            isBalanceHidden = false;

            paymentsTable.setItems(FXCollections.observableArrayList());
        }
    }

    /**
     * Toggles the visibility of the balance between "****" and the full value.
     */
    public void toggleBalanceVisibility() {
        if (!isBalanceHidden) {
            balanceAmountText.setText("****");
            isBalanceHidden = true;
        } else {
            balanceAmountText.setText(fullBalanceText);
            isBalanceHidden = false;
        }
    }

    /**
     * Placeholder for the "Make Payment" button. Shows an info alert.
     */
    @FXML
    private void onMakePayment() {
        showInfo("Payment functionality coming soon.");
    }

    /**
     * Placeholder for the "View Account Details" button. Shows an info alert.
     */
    @FXML
    private void onViewDetails() {
        showInfo("Account statement functionality coming soon.");
    }

    /**
     * Shows a styled information dialog with the given message.
     *
     * @param message the content to display in the alert
     */
    private void showInfo(String message) {
        AlertHelper.showStyledAlert(
                Alert.AlertType.INFORMATION,
                "Information",
                null,
                message
        );
    }

    /**
     * Loads payment history rows for the given account and populates the table.
     *
     * @param account the account whose payment history should be displayed
     */
    private void loadPaymentHistoryForAccount(AccountDto account) {
        List<PaymentHistoryDto> dtos = historyService.getAll();

        var rows = dtos.stream()
                .map(dto -> {
                    String formattedDate = dto.getPaymentDate().format(dateFormatter);
                    String providerName  = fetchProviderName(dto.getProviderId());
                    String serviceName   = fetchServiceName(dto.getServiceId());
                    String totalAmount   = String.format("%.2f", dto.getAmount());
                    String currencyCode  = dto.getCurrency();
                    String statusText    = dto.getStatus();

                    return new PaymentHistoryRow(
                            dto.getId(),
                            formattedDate,
                            providerName,
                            serviceName,
                            totalAmount,
                            currencyCode,
                            statusText
                    );
                })
                .toList();

        paymentsTable.setItems(FXCollections.observableArrayList(rows));
    }

    /**
     * Fetches the provider’s name given its ID.
     *
     * @param providerId the ID of the provider to look up
     * @return the provider’s name if found; otherwise "—"
     */
    private String fetchProviderName(Integer providerId) {
        if (providerId == null) {
            return "—";
        }
        List<ProviderDto> providers = providerService.getProviders();
        return providers.stream()
                .filter(p -> p.getId().equals(providerId))
                .map(ProviderDto::getName)
                .findFirst()
                .orElse("—");
    }

    /**
     * Fetches the service’s name given its ID.
     *
     * @param serviceId the ID of the service to look up
     * @return the service’s type name if found; otherwise "—"
     */
    private String fetchServiceName(Integer serviceId) {
        if (serviceId == null) {
            return "—";
        }
        List<ServiceDto> services = serviceService.getAllServices();
        return services.stream()
                .filter(s -> s.getId().equals(serviceId))
                .map(ServiceDto::getServiceTypeName)
                .findFirst()
                .orElse("—");
    }

    /**
     * Inner class representing one row in the payment history table.
     */
    public static final class PaymentHistoryRow {
        private final UUID            id;
        private final StringProperty  paymentDateFormatted;
        private final StringProperty  providerName;
        private final StringProperty  serviceName;
        private final StringProperty  amount;
        private final StringProperty  currency;
        private final StringProperty  status;

        public PaymentHistoryRow(
                UUID id,
                String paymentDateFormatted,
                String providerName,
                String serviceName,
                String amount,
                String currency,
                String status
        ) {
            this.id                    = id;
            this.paymentDateFormatted  = new SimpleStringProperty(paymentDateFormatted);
            this.providerName          = new SimpleStringProperty(providerName);
            this.serviceName           = new SimpleStringProperty(serviceName);
            this.amount                = new SimpleStringProperty(amount);
            this.currency              = new SimpleStringProperty(currency);
            this.status                = new SimpleStringProperty(status);
        }

        public UUID getId() {
            return id;
        }

        public StringProperty paymentDateFormattedProperty() {
            return paymentDateFormatted;
        }

        public StringProperty providerNameProperty() {
            return providerName;
        }

        public StringProperty serviceNameProperty() {
            return serviceName;
        }

        public StringProperty amountProperty() {
            return amount;
        }

        public StringProperty currencyProperty() {
            return currency;
        }

        public StringProperty statusProperty() {
            return status;
        }
    }
}
