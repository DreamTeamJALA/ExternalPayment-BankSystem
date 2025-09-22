package org.jala.university.presentation.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.ProviderDto;
import org.jala.university.application.dto.ServiceDto;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.dto.PaymentHistoryDto;
import org.jala.university.application.service.ProviderService;
import org.jala.university.application.service.ServiceService;
import org.jala.university.application.service.UserService;
import org.jala.university.application.service.PaymentHistoryService;
import org.jala.university.application.service.PaymentHistoryServiceImpl;
import org.jala.university.commons.presentation.ViewSwitcher;
import org.jala.university.domain.entity.ProviderStatus;
import org.jala.university.domain.entity.ServiceStatus;
import org.jala.university.presentation.ExternalPaymentView;
import org.jala.university.presentation.util.AlertHelper;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class AdminDashboardController implements Initializable {

    @FXML
    private Label totalUsersLabel;
    @FXML
    private Label activeServicesLabel;
    @FXML
    private Label totalServicesLabel;
    @FXML
    private Label activeProvidersLabel;
    @FXML
    private Label totalProvidersLabel;
    @FXML
    private Label totalDepositsLabel;
    @FXML
    private Label totalRegistrationsLabel;

    @FXML
    private TableView<UserDto> recentUsersTable;
    @FXML
    private TableColumn<UserDto, String> userNameColumn;
    @FXML
    private TableColumn<UserDto, String> userSurnameColumn;
    @FXML
    private TableColumn<UserDto, String> userEmailColumn;
    @FXML
    private TableColumn<UserDto, String> userRoleColumn;
    @FXML
    private TableColumn<UserDto, String> userStatusColumn;
    @FXML
    private TableColumn<UserDto, String> userDateColumn;

    @FXML
    private TableView<ServiceDto> recentServicesTable;
    @FXML
    private TableColumn<ServiceDto, String> serviceProviderColumn;
    @FXML
    private TableColumn<ServiceDto, String> serviceTypeColumn;
    @FXML
    private TableColumn<ServiceDto, String> serviceCountryColumn;
    @FXML
    private TableColumn<ServiceDto, String> serviceRegionColumn;
    @FXML
    private TableColumn<ServiceDto, String> serviceDateColumn;
    @FXML
    private TableColumn<ServiceDto, String> serviceStatusColumn;

    @FXML
    private TableView<ProviderDto> recentProvidersTable;
    @FXML
    private TableColumn<ProviderDto, String> provNameColumn;
    @FXML
    private TableColumn<ProviderDto, String> provInstitutionColumn;
    @FXML
    private TableColumn<ProviderDto, String> provStatusColumn;
    @FXML
    private TableColumn<ProviderDto, String> provDateColumn;

    private static final int RECENT_USERS_LIMIT = 10;

    private final UserService userService = ServiceFactoryExternalPayment.userService();
    private final ServiceService serviceService = ServiceFactoryExternalPayment.serviceService();
    private final ProviderService providerService = ServiceFactoryExternalPayment.providerService();
    private final PaymentHistoryService historyService = new PaymentHistoryServiceImpl();

    /**
     * Initializes the dashboard view with summary data including users, services, providers, and total deposits.
     * This method fetches data from backend services and populates the UI elements (labels and tables)
     * with relevant information such as total and active users/services/providers,
     * recent entries, and total payment records.
     *
     * @param location
     * @param resources
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            int totalUsers = userService.getTotalUsers();
            totalUsersLabel.setText(String.valueOf(totalUsers));

            List<UserDto> recentUsers = userService.getRecentUsers(RECENT_USERS_LIMIT);
            userNameColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getName()));
            userSurnameColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getSurname()));
            userEmailColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getEmail()));
            userRoleColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getRole().toString()));
            userStatusColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getStatus().toString()));
            userDateColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getCreatedAt().toString()));
            recentUsersTable.setItems(FXCollections.observableArrayList(recentUsers));

            List<ServiceDto> services = serviceService.getAllServices();
            long approvedCount = services.stream()
                    .filter(s -> s.getStatus() == ServiceStatus.APPROVED)
                    .count();
            activeServicesLabel.setText(String.valueOf(approvedCount));
            totalServicesLabel.setText(String.valueOf(services.size()));

            serviceProviderColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getProviderName()));
            serviceTypeColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getServiceTypeName()));
            serviceCountryColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getCountry()));
            serviceRegionColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getRegion()));
            serviceDateColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getCreatedAt().toString()));
            serviceStatusColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getStatus().toString()));
            recentServicesTable.setItems(FXCollections.observableArrayList(services));


            List<ProviderDto> providers = providerService.getProviders();
            long activeProvCount = providers.stream()
                    .filter(p -> p.getStatus() == ProviderStatus.ACTIVE)
                    .count();
            activeProvidersLabel.setText(String.valueOf(activeProvCount));
            totalProvidersLabel.setText(String.valueOf(providers.size()));

            provNameColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getName()));
            provInstitutionColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getInstitutionName()));
            provStatusColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getStatus().toString()));
            provDateColumn.setCellValueFactory(c ->
                    new SimpleStringProperty(c.getValue().getCreatedAt().toString()));
            recentProvidersTable.setItems(FXCollections.observableArrayList(providers));

            List<PaymentHistoryDto> historyList = historyService.getAll();
            totalDepositsLabel.setText(String.valueOf(historyList.size()));

            int totalRegs = totalUsers + services.size() + providers.size();
            totalRegistrationsLabel.setText(String.valueOf(totalRegs));

        } catch (Exception e) {
            totalUsersLabel.setText("0");
            activeServicesLabel.setText("0");
            totalServicesLabel.setText("0");
            activeProvidersLabel.setText("0");
            totalProvidersLabel.setText("0");
            totalDepositsLabel.setText("0");
            totalRegistrationsLabel.setText("0");
        }
    }

    @FXML
    private void onCreateUser() {
        try {
            ViewSwitcher.switchTo(ExternalPaymentView.SIGNUP.getView());
        } catch (Exception e) {
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    null,
                    "Unable to open the user registration form."
            );
        }
    }

    @FXML
    private void onCreateService() {
        try {
            ViewSwitcher.switchTo(ExternalPaymentView.ADD_SERVICE.getView());
        } catch (Exception e) {
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    null,
                    "Unable to open the service creation form."
            );
        }
    }

    @FXML
    private void onAddProvider() {
        try {
            ViewSwitcher.switchTo(ExternalPaymentView.ADD_PROVIDER.getView());
        } catch (Exception e) {
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    null,
                    "Unable to open the add provider form."
            );
        }
    }
}
