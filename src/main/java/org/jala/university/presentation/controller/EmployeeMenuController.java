package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ScrollPane;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.commons.presentation.ViewSwitcher;
import org.jala.university.presentation.ExternalPaymentView;
import org.jala.university.presentation.util.AlertHelper;

import java.io.IOException;
import java.util.Optional;

/**
 * Controller for the employee menu.
 * Dynamically loads FXML fragments into the central ScrollPane.
 */
public final class EmployeeMenuController extends BaseController {

    @FXML
    private ScrollPane mainScrollPane;

    /** Runs after the FXML menu is loaded. */
    @FXML
    private void initialize() {
        loadMainContent("employee-dashboard.fxml");
    }

    /**
     * Loads an FXML fragment into the central ScrollPane.
     * @param fxmlName the FXML file name to load
     */
    private void loadMainContent(String fxmlName) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/" + fxmlName)
            );
            Node content = loader.load();
            mainScrollPane.setContent(content);
        } catch (IOException e) {
            showError("Failed to load view: " + fxmlName);
        }
    }

    @FXML
    private void onSearchDebts() {
        loadMainContent("debt-consultation.fxml");
    }

    @FXML
    private void onDashboard() {
        loadMainContent("employee-dashboard.fxml");
    }

    @FXML
    private void onCreateUser() {
        loadMainContent("signup.fxml");
    }

    @FXML
    private void onListUsers() {
        loadMainContent("list-users.fxml");
    }

    @FXML
    private void onListServices() {
        loadMainContent("service-search-employee.fxml");
    }

    @FXML
    private void onListProviders() {
        loadMainContent("list-providers-employee.fxml");
    }

    @FXML
    private void onSettings() {
        loadMainContent("settings.fxml");
    }

    @FXML
    private void onLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Logout");
        confirm.setHeaderText("Are you sure you want to log out?");
        confirm.setContentText("The current session will be closed.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                ViewSwitcher.switchTo(ExternalPaymentView.LOGIN.getView());
            } catch (Exception ex) {
                showError("Error while logging out.");
            }
        }
    }

    private void showError(String msg) {
        AlertHelper.showStyledAlert(
                Alert.AlertType.ERROR,
                "Error",
                null,
                msg
        );
    }
}
