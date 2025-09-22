package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.service.UserService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.commons.presentation.ViewSwitcher;
import org.jala.university.presentation.ExternalPaymentView;
import org.jala.university.presentation.session.SessionManager;
import org.jala.university.presentation.util.AlertHelper;

/**
 * Controller for the login form. Verifies credentials, inyecta sesión en SessionManager
 * y redirecciona al menú correspondiente según el rol.
 */
public class LoginController extends BaseController {
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;

    private final UserService userService;

    public LoginController() {
        this.userService = ServiceFactoryExternalPayment.userService();
    }

    @FXML
    private void onLogin(ActionEvent actionEvent) {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Please enter both email and password.");
            return;
        }

        try {
            UserDto user = userService.findByEmail(email);

            if (user == null || !userService.verifyPassword(password, user.getPasswordHash())) {
                showAlert(Alert.AlertType.ERROR, "Invalid email or password");
                return;
            }

            SessionManager.login(user);

            switch (user.getRole()) {
                case ADMIN -> ViewSwitcher.switchTo(ExternalPaymentView.ADMIN_MENU.getView());
                case EMPLOYEE -> ViewSwitcher.switchTo(ExternalPaymentView.EMPLOYEE_MENU.getView());
                case CLIENT -> ViewSwitcher.switchTo(ExternalPaymentView.CLIENT_MENU.getView());
                default -> showAlert(Alert.AlertType.ERROR, "Unrecognized role");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Connection error: " + e.getMessage());
        }
    }

    @FXML
    private void onCancel() {
        ViewSwitcher.switchTo(ExternalPaymentView.MAIN.getView());
    }

    @FXML
    private void onBack() {
        ViewSwitcher.switchTo(ExternalPaymentView.MAIN.getView());
    }


    private void showAlert(Alert.AlertType type, String message) {
        String title = switch (type) {
            case ERROR -> "Error";
            case WARNING -> "Warning";
            default -> "Message";
        };
        AlertHelper.showStyledAlert(type, title, null, message);
    }
}
