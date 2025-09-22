package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.AccountDto;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.facade.AccountFacade;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.commons.presentation.ViewSwitcher;
import org.jala.university.presentation.ExternalPaymentView;
import org.jala.university.presentation.session.SessionManager;
import org.jala.university.presentation.util.AlertHelper;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Consumer;

/**
 * Main controller for the client menu.
 * Now retrieves the active user and account from {@link SessionManager},
 * instead of using a specific client context.
 */
public final class ClientMenuController extends BaseController implements Initializable {

    /**
     * Global instance so other controllers (like ViewRatesController) can update the account.
     */
    public static ClientMenuController instance;
    private final AccountFacade accountFacade;
    private UserDto currentUser;
    private AccountDto currentAccount;

    @FXML
    private Label clientNameLabel;
    @FXML
    private Button balanceToggleButton;
    @FXML
    private ScrollPane mainScrollPane;

    private ClientDashboardController dashboardController;
    private String fullBalanceText;
    private boolean isBalanceHidden = false;

    public ClientMenuController() {
        instance = this;
        this.accountFacade = ServiceFactoryExternalPayment.accountFacade();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) {
            showAlert(Alert.AlertType.ERROR, "No active user session");
            ViewSwitcher.switchTo(ExternalPaymentView.LOGIN.getView());
            return;
        }
        clientNameLabel.setText(currentUser.getName() + " " + currentUser.getSurname());

        currentAccount = SessionManager.getCurrentAccount();
        if (currentAccount != null) {
            fullBalanceText = currentAccount.getCurrency().getSymbol()
                    + String.format("%.2f", currentAccount.getBalance());
        } else {
            fullBalanceText = "$0.00";
            showAlert(Alert.AlertType.WARNING, "This user has no associated account.");
        }

        balanceToggleButton.setText("Hide Balance");
        isBalanceHidden = false;

        dashboardController = loadAndInject(
                "client-dashboard.fxml",
                controller -> controller.setAccount(currentAccount)
        );
    }

    private <T> T loadAndInject(String fxmlName, Consumer<T> injector) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxmlName));
            Node content = loader.load();
            mainScrollPane.setContent(content);
            T controller = loader.getController();
            injector.accept(controller);
            return controller;
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Could not load view: " + fxmlName + "\n" + e.getMessage());
            return null;
        }
    }

    @FXML
    private void onToggleBalance() {
        isBalanceHidden = !isBalanceHidden;
        balanceToggleButton.setText(isBalanceHidden ? "Show Balance" : "Hide Balance");
        if (dashboardController != null) {
            dashboardController.toggleBalanceVisibility();
        }
    }

    @FXML
    private void onLogout() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Logout");
        confirmation.setHeaderText("Are you sure you want to log out?");
        confirmation.setContentText("You will need to log in again to access your account.");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            SessionManager.logout();
            ViewSwitcher.switchTo(ExternalPaymentView.LOGIN.getView());
        }
    }

    @FXML
    public void onHome() {
        dashboardController = loadAndInject(
                "client-dashboard.fxml",
                controller -> controller.setAccount(currentAccount)
        );
    }

    @FXML
    private void onSearchServices() {
        ServiceSearchClientController ctrl = loadAndInject("service-search-client.fxml", c -> {
        });
        if (ctrl != null) {
            ctrl.setContext(getContext());
        }
    }

    @FXML
    private void onFavorites() {
        FavoriteServicesController ctrl = loadAndInject("favorites-services.fxml", c -> {
        });
        if (ctrl != null) {
            ctrl.setContext(getContext());
        }
    }

    @FXML
    private void onHistory() {
        PaymentHistoryController ctrl = loadAndInject(
                "payment-history.fxml",
                (PaymentHistoryController c) -> {
                });
    }

    @FXML
    private void onSettings() {
        // Implementation pending
    }

    @FXML
    private void onMakePayment() {
        // Implementation pending
    }

    @FXML
    private void onViewDetails() {
        // Implementation pending
    }

    /**
     * Updates the account displayed in the dashboard (e.g., after a payment).
     *
     * @param updatedAccount the new {@link AccountDto} to display on screen.
     */
    public void updateAccount(AccountDto updatedAccount) {
        this.currentAccount = updatedAccount;
        if (dashboardController != null) {
            dashboardController.setAccount(updatedAccount);
        }
    }

    public AccountDto getCurrentAccount() {
        return this.currentAccount;
    }

    private void showAlert(Alert.AlertType type, String message) {
        String title = (type == Alert.AlertType.ERROR) ? "Error" : "Warning";
        AlertHelper.showStyledAlert(type, title, null, message);
    }
}
