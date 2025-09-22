package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.AccountDto;
import org.jala.university.application.dto.PaymentRequestDto;
import org.jala.university.application.dto.PaymentResultDto;
import org.jala.university.application.dto.ServiceDto;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.facade.PaymentFacade;
import org.jala.university.presentation.session.SessionManager;
import org.jala.university.presentation.util.AlertHelper;

import java.io.IOException;
import java.util.List;

/**
 * Controller for the payment summary window.
 * Designed for extension: each public method must be documented.
 */
public class PaymentSummaryController {

    @FXML private Label lblProviderName;
    @FXML private Label lblServiceName;
    @FXML private Label lblUserName;
    @FXML private Label lblAccountNumber;
    @FXML private TableView<PaymentRequestDto.RateItemDto> tblSelectedRates;
    @FXML private TableColumn<PaymentRequestDto.RateItemDto, String> colItemName;
    @FXML private TableColumn<PaymentRequestDto.RateItemDto, Double> colItemCost;
    @FXML private TableColumn<PaymentRequestDto.RateItemDto, String> colItemCurrency;
    @FXML private Label lblCurrentBalance;
    @FXML private Label lblAmountToPay;
    @FXML private Label lblNewBalance;
    @FXML private VBox messageContainer;
    @FXML private Label lblSufficiencyMessage;
    @FXML private Button btnConfirm;
    @FXML private Button btnCancel;

    private PaymentFacade paymentFacade;
    private ServiceDto serviceDto;
    private AccountDto userAccount;
    private AccountDto providerAccount;
    private List<PaymentRequestDto.RateItemDto> selectedDtos;
    private Runnable onSuccess;

    /**
     * Initializes table columns and buttons.
     */
    @FXML
    public void initialize() {
        colItemName.setCellValueFactory(param ->
                new javafx.beans.property.SimpleStringProperty(param.getValue().name()));
        colItemCost.setCellValueFactory(param ->
                new javafx.beans.property.SimpleDoubleProperty(param.getValue().cost()).asObject());
        colItemCurrency.setCellValueFactory(param ->
                new javafx.beans.property.SimpleStringProperty(param.getValue().currency()));
        messageContainer.setVisible(false);
        paymentFacade = ServiceFactoryExternalPayment.paymentFacade();

        btnCancel.setOnAction(evt -> onCancelClicked());
        btnConfirm.setOnAction(evt -> onConfirmClicked());
    }

    /**
     * Initializes screen data with pending payment information.
     *
     * @param serviceDto    Service DTO
     * @param selectedDtos  List of selected items
     * @param providerAcct  Provider account
     * @param onSuccess     Callback after successful payment
     */
    public void initSummary(final ServiceDto serviceDto,
                            final List<PaymentRequestDto.RateItemDto> selectedDtos,
                            final AccountDto providerAcct,
                            final Runnable onSuccess) {
        this.serviceDto = serviceDto;
        this.userAccount = SessionManager.getCurrentAccount();
        this.providerAccount = providerAcct;
        this.selectedDtos = selectedDtos;
        this.onSuccess = onSuccess;

        lblProviderName.setText(serviceDto.getProviderName());
        lblServiceName.setText(serviceDto.getServiceTypeName());
        lblUserName.setText(userAccount.getName());
        lblAccountNumber.setText(userAccount.getAccountNumber());
        tblSelectedRates.setItems(FXCollections.observableArrayList(selectedDtos));

        double currentBal = userAccount.getBalance();
        lblCurrentBalance.setText(String.format(
                "%.2f %s", currentBal, userAccount.getCurrency().name()
        ));

        double totalToPay = selectedDtos.stream()
                .mapToDouble(PaymentRequestDto.RateItemDto::cost)
                .sum();
        String payCurrency = selectedDtos.get(0).currency();
        lblAmountToPay.setText(String.format("%.2f %s", totalToPay, payCurrency));

        double newBal;
        if (payCurrency.equals(userAccount.getCurrency().name())) {
            newBal = currentBal - totalToPay;
        } else {
            newBal = currentBal - new org.jala.university.application.service.CurrencyConversionServiceImpl()
                    .convert(totalToPay, payCurrency, userAccount.getCurrency().name());
        }
        lblNewBalance.setText(String.format("%.2f %s",
                newBal, userAccount.getCurrency().name()
        ));

        messageContainer.setVisible(true);
        if (newBal >= 0) {
            lblSufficiencyMessage.setText("Sufficient funds to complete the payment.");
            messageContainer.getStyleClass().setAll("message-container", "sufficient");
            lblSufficiencyMessage.getStyleClass().setAll("message-label", "sufficient-text");
        } else {
            lblSufficiencyMessage.setText("Insufficient funds. You cannot confirm the payment.");
            messageContainer.getStyleClass().setAll("message-container", "insufficient");
            lblSufficiencyMessage.getStyleClass().setAll("message-label", "insufficient-text");
            btnConfirm.setDisable(true);
        }
    }

    /**
     * Closes the payment summary window without processing anything.
     */
    private void onCancelClicked() {
        Stage stage = (Stage) btnCancel.getScene().getWindow();
        stage.close();
    }

    /**
     * Executed when clicking "Confirm". Validates and, if successful,
     * opens the voucher dialog and records the payment.
     */
    @FXML
    private void onConfirmClicked() {
        UserDto currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) {
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    null,
                    "No session user information found."
            );
            return;
        }

        PaymentRequestDto request = new PaymentRequestDto(
                userAccount,
                providerAccount,
                serviceDto,
                selectedDtos,
                currentUser
        );

        PaymentResultDto result = paymentFacade.pay(request);

        if (result == null) {
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    null,
                    "No response received from the payment system."
            );
            return;
        }

        AlertHelper.showStyledAlert(
                result.success() ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR,
                result.success() ? "Payment successful" : "Payment failed",
                null,
                result.message()
        );

        if (result.success()) {
            userAccount.setBalance(result.newPayerBalance());
            SessionManager.getCurrentAccount().setBalance(result.newPayerBalance());

            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/voucher-dialog.fxml"));
                Parent root = loader.load();
                VoucherController vc = loader.getController();

                double totalToPay = selectedDtos.stream()
                        .mapToDouble(PaymentRequestDto.RateItemDto::cost)
                        .sum();

                vc.setVoucherData(
                        result,
                        serviceDto,
                        userAccount,
                        selectedDtos,
                        totalToPay
                );

                Stage dialog = new Stage();
                dialog.initOwner(btnConfirm.getScene().getWindow());
                dialog.initModality(Modality.APPLICATION_MODAL);
                dialog.setTitle("Payment Voucher");
                dialog.setScene(new Scene(root));
                dialog.showAndWait();
            } catch (IOException e) {
                AlertHelper.showStyledAlert(
                        Alert.AlertType.ERROR,
                        "Error",
                        null,
                        "Could not load the voucher."
                );
            }

            Stage stage = (Stage) btnConfirm.getScene().getWindow();
            stage.close();
        }
    }
}
