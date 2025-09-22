package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.beans.binding.Bindings;
import javafx.scene.control.ListCell;
import javafx.util.StringConverter;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.AccountDto;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.service.UserService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.commons.presentation.ViewSwitcher;
import org.jala.university.domain.entity.AccountStatus;
import org.jala.university.domain.entity.Currency;
import org.jala.university.domain.entity.UserRole;
import org.jala.university.application.facade.AccountFacade;
import org.jala.university.presentation.ExternalPaymentView;
import org.jala.university.presentation.util.AlertHelper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

/**
 * Controller for the user registration form.
 * Handles user creation and associated account setup for clients.
 */
public class SignupController extends BaseController {
    private static final int ACCOUNT_NUMBER_LENGTH = 20;
    private static final int SEQUENTIAL_START_INDEX = 14;

    private final UserService userService;
    private final AccountFacade accountFacade;

    @FXML
    private TextField nameField;
    @FXML
    private TextField surnameField;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private ComboBox<UserRole> roleComboBox;
    @FXML
    private VBox accountSection;
    @FXML
    private TextField accountNumberField;
    @FXML
    private ComboBox<Currency> currencyComboBox;
    @FXML
    private ComboBox<AccountStatus> statusComboBox;
    @FXML
    private TextField createdDateField;
    @FXML
    private TextField clientNameField;
    @FXML
    private TextField balanceField;

    public SignupController() {
        this.accountFacade = ServiceFactoryExternalPayment.accountFacade();
        this.userService = ServiceFactoryExternalPayment.userService();
    }

    /**
     * Initializes UI components and sets up form bindings.
     */
    @FXML
    public void initialize() {
        roleComboBox.getItems().setAll(UserRole.values());
        clientNameField.textProperty().bind(
                Bindings.concat(nameField.textProperty(), " ", surnameField.textProperty())
        );

        setupCurrencyComboBox();
        setupRoleListener();
    }

    private void setupCurrencyComboBox() {
        currencyComboBox.setCellFactory(lv -> new ListCell<Currency>() {
            @Override
            protected void updateItem(Currency item, boolean empty) {
                super.updateItem(item, empty);
                setText(item == null ? "" : item.getName() + " (" + item.getSymbol() + ")");
            }
        });

        currencyComboBox.setConverter(new StringConverter<Currency>() {
            @Override
            public String toString(Currency currency) {
                return currency == null ? "" : currency.getName() + " (" + currency.getSymbol() + ")";
            }

            @Override
            public Currency fromString(String string) {
                return null;
            }
        });
    }

    private void setupRoleListener() {
        roleComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean isClient = newVal == UserRole.CLIENT;
            accountSection.setVisible(isClient);
            accountSection.setManaged(isClient);
            if (isClient) {
                loadAccountData();
            }
        });
    }

    private void loadAccountData() {
        accountNumberField.setText(generateAccountNumber());
        currencyComboBox.getItems().setAll(Currency.values());
        currencyComboBox.setValue(Currency.USD);
        statusComboBox.getItems().setAll(AccountStatus.values());
        statusComboBox.setValue(AccountStatus.ACTIVE);
        createdDateField.setText(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm"))
        );
        balanceField.setText("0.00");
    }

    /**
     * Generates a new account number following banking standards.
     *
     * @return formatted 20-digit account number
     * @throws IllegalStateException if existing accounts cannot be retrieved
     */
    private String generateAccountNumber() {
        String bankCode = "0101";
        String branchCode = "1234";
        String accountType = "01";

        List<AccountDto> allAccounts = accountFacade.findAll();
        if (allAccounts == null) {
            throw new IllegalStateException("Could not retrieve existing accounts.");
        }

        long lastSequential = allAccounts.stream()
                .map(AccountDto::getAccountNumber)
                .filter(acc -> acc != null && acc.length() == ACCOUNT_NUMBER_LENGTH)
                .map(acc -> acc.substring(SEQUENTIAL_START_INDEX))
                .mapToLong(Long::parseLong)
                .max()
                .orElse(0L);

        long nextSequential = lastSequential + 1;
        String sequentialPart = String.format("%010d", nextSequential);

        return bankCode + branchCode + accountType + sequentialPart;
    }

    private void validateUserFields() {
        if (nameField.getText().isEmpty()
                || surnameField.getText().isEmpty()
                || emailField.getText().isEmpty()
                || passwordField.getText().isEmpty()
                || roleComboBox.getValue() == null) {
            throw new IllegalArgumentException("All fields are required");
        }
        if (!passwordField.getText().equals(confirmPasswordField.getText())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        if (roleComboBox.getValue() == UserRole.CLIENT
                && (currencyComboBox.getValue() == null
                || statusComboBox.getValue() == null)) {
            throw new IllegalArgumentException("Please fill all account fields");
        }
    }

    /**
     * Handles the user creation process including validation and account setup.
     */
    @FXML
    private void onCreateUser() {
        try {
            validateUserFields();
            UserDto userDto = buildUserDto();
            UserDto createdUser = userService.createUser(userDto);

            if (createdUser.getRole() == UserRole.CLIENT) {
                createClientAccount(createdUser, generateAccountNumber());
                showAlert("User and account created successfully", Alert.AlertType.INFORMATION);
            } else {
                showAlert("User created successfully", Alert.AlertType.INFORMATION);
            }
            clearForm();
        } catch (Exception e) {
            showAlert("Error: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private UserDto buildUserDto() {
        return UserDto.builder()
                .name(nameField.getText())
                .surname(surnameField.getText())
                .email(emailField.getText())
                .passwordHash(passwordField.getText())
                .role(roleComboBox.getValue())
                .createdAt(new Date())
                .build();
    }

    private void createClientAccount(UserDto userDto, String accountNumber) {
        AccountDto accountDto = AccountDto.builder()
                .accountNumber(accountNumber)
                .name(userDto.getName() + " " + userDto.getSurname())
                .balance(0.0)
                .currency(currencyComboBox.getValue())
                .status(AccountStatus.ACTIVE)
                .build();
        AccountDto created = accountFacade.create(accountDto);
        accountFacade.linkToUser(created, userDto);
    }

    /**
     * Clears the form fields and hides the account section.
     */
    @FXML
    private void onCancel() {
        clearForm();
    }

    @FXML
    private void onBack() {
        ViewSwitcher.switchTo(ExternalPaymentView.MAIN.getView());
    }


    private void clearForm() {
        nameField.clear();
        surnameField.clear();
        emailField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
        roleComboBox.getSelectionModel().clearSelection();
        accountSection.setVisible(false);
        accountSection.setManaged(false);
    }

    private void showAlert(String message, Alert.AlertType type) {
        String title = switch (type) {
            case ERROR -> "Error";
            case INFORMATION -> "Success";
            case WARNING -> "Warning";
            default -> "Message";
        };
        AlertHelper.showStyledAlert(type, title, null, message);
    }
}
