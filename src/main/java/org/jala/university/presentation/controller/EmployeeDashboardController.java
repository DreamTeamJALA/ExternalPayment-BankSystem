package org.jala.university.presentation.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.ProviderDto;
import org.jala.university.application.dto.ServiceDto;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.service.ProviderService;
import org.jala.university.application.service.ServiceService;
import org.jala.university.application.service.UserService;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public final class EmployeeDashboardController implements Initializable {


    @FXML
    private Label totalUsersLabel;
    @FXML
    private Label totalServicesLabel;
    @FXML
    private Label totalProvidersLabel;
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
    private TableColumn<ServiceDto, String> serviceStatusColumn;
    @FXML
    private TableColumn<ServiceDto, String> serviceDateColumn;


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

    /**
     * Initializes the dashboard view with data for total users, services, and providers.
     * Fetches data from services and populates labels and tables accordingly.
     *
     * @param location
     * @param resources
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            int totalUsers = userService.getTotalUsers();
            totalUsersLabel.setText(String.valueOf(totalUsers));

            List<ServiceDto> services = serviceService.getAllServices();
            totalServicesLabel.setText(String.valueOf(services.size()));

            List<ProviderDto> providers = providerService.getProviders();
            totalProvidersLabel.setText(String.valueOf(providers.size()));

            int totalRegistrations = totalUsers + services.size() + providers.size();
            totalRegistrationsLabel.setText(String.valueOf(totalRegistrations));

            setupUsersTable();
            setupServicesTable(services);
            setupProvidersTable(providers);

        } catch (Exception e) {
            totalUsersLabel.setText("0");
            totalServicesLabel.setText("0");
            totalProvidersLabel.setText("0");
            totalRegistrationsLabel.setText("0");
        }
    }

    private void setupUsersTable() {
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
        recentUsersTable.setItems(
                FXCollections.observableArrayList(userService.getRecentUsers(RECENT_USERS_LIMIT)));
    }

    private void setupServicesTable(List<ServiceDto> services) {
        serviceProviderColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getProviderName()));
        serviceTypeColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getServiceTypeName()));
        serviceCountryColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCountry()));
        serviceRegionColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getRegion()));
        serviceStatusColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getStatus().toString()));
        serviceDateColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCreatedAt().toString()));
        recentServicesTable.setItems(FXCollections.observableArrayList(services));
    }

    private void setupProvidersTable(List<ProviderDto> providers) {
        provNameColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getName()));
        provInstitutionColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getInstitutionName()));
        provStatusColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getStatus().toString()));
        provDateColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCreatedAt().toString()));
        recentProvidersTable.setItems(FXCollections.observableArrayList(providers));
    }
}
