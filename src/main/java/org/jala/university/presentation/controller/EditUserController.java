package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.service.UserService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.commons.presentation.ViewSwitcher;
import org.jala.university.domain.entity.UserRole;
import org.jala.university.domain.entity.UserStatus;
import org.jala.university.ServiceFactoryExternalPayment;
import org.mindrot.jbcrypt.BCrypt;
import org.jala.university.presentation.ExternalPaymentView;
import org.jala.university.presentation.util.AlertHelper;

/**
 * Controller for user editing operations.
 * Handles user data modification including password changes and role/status updates.
 */
public class EditUserController extends BaseController {
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserService userService = ServiceFactoryExternalPayment.userService();
    private UserDto userToEdit;

    @FXML private TextField nameField;
    @FXML private TextField surnameField;
    @FXML private TextField emailField;
    @FXML private ComboBox<UserRole> roleComboBox;
    @FXML private ComboBox<UserStatus> statusComboBox;
    @FXML private CheckBox changePasswordCheck;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;

    /**
     * Initializes UI components and loads user data for editing.
     */
    @FXML
    public void initialize() {
        userToEdit = ListUserController.selectedUserForEdit;
        configureRoleComboBox();
        configureStatusComboBox();
        loadUserData();
        configurePasswordFields();
    }

    private void configureRoleComboBox() {
        roleComboBox.getItems().setAll(UserRole.values());
        roleComboBox.setConverter(createRoleConverter());
    }

    private void configureStatusComboBox() {
        statusComboBox.getItems().setAll(UserStatus.values());
        statusComboBox.setConverter(createStatusConverter());
    }

    private StringConverter<UserRole> createRoleConverter() {
        return new StringConverter<>() {
            @Override
            public String toString(UserRole role) {
                return (role == null) ? "" : capitalize(role.name());
            }

            @Override
            public UserRole fromString(String string) {
                return UserRole.valueOf(string.toUpperCase());
            }
        };
    }

    private StringConverter<UserStatus> createStatusConverter() {
        return new StringConverter<>() {
            @Override
            public String toString(UserStatus status) {
                return (status == null) ? "" : capitalize(status.name());
            }

            @Override
            public UserStatus fromString(String string) {
                return UserStatus.valueOf(string.toUpperCase());
            }
        };
    }

    private String capitalize(String str) {
        return str.charAt(0) + str.substring(1).toLowerCase();
    }

    private void configurePasswordFields() {
        passwordField.setDisable(true);
        confirmPasswordField.setDisable(true);
        passwordField.disableProperty().bind(changePasswordCheck.selectedProperty().not());
        confirmPasswordField.disableProperty().bind(changePasswordCheck.selectedProperty().not());

        changePasswordCheck.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                passwordField.clear();
                confirmPasswordField.clear();
            }
        });
    }

    private void loadUserData() {
        if (userToEdit == null) {
            showAlert("Error", "No user selected", Alert.AlertType.ERROR);
            closeWindow();
            return;
        }
        populateUserFields();
    }

    private void populateUserFields() {
        nameField.setText(userToEdit.getName());
        surnameField.setText(userToEdit.getSurname());
        emailField.setText(userToEdit.getEmail());
        emailField.setDisable(true);
        roleComboBox.setValue(userToEdit.getRole());
        statusComboBox.setValue(userToEdit.getStatus());
    }

    /**
     * Handles the save action when user confirms changes.
     * Validates form data before updating user information.
     */
    @FXML
    private void handleSaveAction() {
        if (validateForm() && confirmUserAction("Save Changes?")) {
            updateUser();
            navigateToUserList();
        }
    }

    private boolean validateForm() {
        return validateRequiredFields() && validatePasswordIfNeeded();
    }

    private boolean validateRequiredFields() {
        if (nameField.getText().isBlank() || surnameField.getText().isBlank()) {
            showWarning("Required Fields", "Name and surname are mandatory");
            return false;
        }
        return true;
    }

    private boolean validatePasswordIfNeeded() {
        return !changePasswordCheck.isSelected() || validatePassword();
    }

    private boolean validatePassword() {
        String password = passwordField.getText();
        if (password.isEmpty()) {
            showWarning("Password Required", "You must enter a new password");
            return false;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            showWarning("Weak Password", "Minimum 8 characters required");
            return false;
        }
        if (!password.equals(confirmPasswordField.getText())) {
            showWarning("Validation Error", "Passwords do not match");
            return false;
        }
        return true;
    }

    private void updateUser() {
        updateBasicInfo();
        updatePasswordIfNeeded();
        saveUserChanges();
    }

    private void updateBasicInfo() {
        userToEdit.setName(nameField.getText().trim());
        userToEdit.setSurname(surnameField.getText().trim());
        userToEdit.setRole(roleComboBox.getValue());
        userToEdit.setStatus(statusComboBox.getValue());
    }

    private void updatePasswordIfNeeded() {
        if (changePasswordCheck.isSelected()) {
            String hashedPassword = BCrypt.hashpw(passwordField.getText(), BCrypt.gensalt());
            userToEdit.setPasswordHash(hashedPassword);
        }
    }

    private void saveUserChanges() {
        try {
            userService.updateUser(userToEdit);
            ListUserController.selectedUserForEdit = null;
        } catch (Exception e) {
            showError("Save Error", e.getMessage());
        }
    }

    @FXML
    private void onCancel() {
        ViewSwitcher.switchTo(ExternalPaymentView.LIST_USERS.getView());
    }

    private void navigateToUserList() {
        ViewSwitcher.switchTo(ExternalPaymentView.LIST_USERS.getView());
    }

    private void closeWindow() {
        emailField.getScene().getWindow().hide();
    }

    private void showWarning(String title, String message) {
        showAlert(title, message, Alert.AlertType.WARNING);
    }

    private void showError(String title, String message) {
        showAlert(title, message, Alert.AlertType.ERROR);
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        AlertHelper.showStyledAlert(type, title, null, message);
    }

    /**
     * Displays a confirmation dialog for user actions.
     * @param message The confirmation message to display
     * @return true if user confirms the action, false otherwise
     */
    private boolean confirmUserAction(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Action");
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait().filter(response -> response == ButtonType.OK).isPresent();
    }
}
