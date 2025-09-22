package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.commons.presentation.ViewSwitcher;
import org.jala.university.presentation.ExternalPaymentView;

/**
 * Controller for the main view.
 * Handles navigation to login and user creation views.
 */
public class MainViewController extends BaseController {

    /**
     * Handles navigation to the login view.
     * @param actionEvent event triggered by user action
     */
    @FXML
    public final void onLogin(ActionEvent actionEvent) {
        try {
            ViewSwitcher.switchTo(ExternalPaymentView.LOGIN.getView());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles navigation to the user registration (signup) view.
     */
    @FXML
    private void onCreateUser() {
        try {
            ViewSwitcher.switchTo(ExternalPaymentView.SIGNUP.getView());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
