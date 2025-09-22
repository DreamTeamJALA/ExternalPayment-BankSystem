package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ScrollPane;
import org.jala.university.commons.presentation.ViewSwitcher;
import org.jala.university.presentation.ExternalPaymentView;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.presentation.util.AlertHelper;

import java.io.IOException;
import java.util.Optional;

/**
 * Controller for the administrator menu.
 * Dynamically loads fragments into the central ScrollPane.
 */
public class AdminMenuController extends BaseController {

    @FXML
    private ScrollPane mainScrollPane;

    /**
     * Runs after the menu FXML is loaded.
     */
    @FXML
    private void initialize() {
        loadMainContent("admin-dashboard.fxml");
    }

    /**
     * Loads an FXML fragment into the central scrollPane.
     *
     * @param fxmlName the name of the FXML file to load
     */
    private void loadMainContent(String fxmlName) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/" + fxmlName)
            );
            Node content = loader.load();
            mainScrollPane.setContent(content);
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    null,
                    "Could not load the view: " + fxmlName + "\n" + e.getMessage()
            );
        }
    }


    @FXML
    private void onDashboard() {
        loadMainContent("admin-dashboard.fxml");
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
    private void onCreateService() {
        loadMainContent("add-service.fxml");
    }

    @FXML
    private void onListServices() {
        loadMainContent("list-services.fxml");
    }

    @FXML
    private void onAddProvider() {
        loadMainContent("add-provider.fxml");
    }

    @FXML
    private void onListProviders() {
        loadMainContent("list-providers-admin.fxml");
    }

    @FXML
    private void onSettings() {

    }

    @FXML
    private void onSearchDebts() {
        loadMainContent("debt-consultation.fxml");
    }

    @FXML
    private void onLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "You will be returned to the login screen.",
                ButtonType.OK, ButtonType.CANCEL
        );
        confirm.setTitle("Log Out");
        confirm.setHeaderText("Are you sure you want to log out?");
        confirm.getDialogPane().getStylesheets().add(
                AlertHelper.class.getResource("/css/styles.css").toExternalForm()
        );
        confirm.getDialogPane().getStyleClass().add("warning");
        Optional<ButtonType> opt = confirm.showAndWait();
        if (opt.isPresent() && opt.get() == ButtonType.OK) {
            try {
                ViewSwitcher.switchTo(ExternalPaymentView.LOGIN.getView());
            } catch (Exception ex) {
                AlertHelper.showStyledAlert(
                        Alert.AlertType.ERROR,
                        "Error",
                        null,
                        "Error during logout."
                );
            }
        }
    }
}
