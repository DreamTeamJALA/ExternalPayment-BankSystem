package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.AccountDto;
import org.jala.university.application.dto.ServiceDto;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.facade.AccountFacade;
import org.jala.university.application.service.ServiceService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.commons.presentation.ViewContext;
import org.jala.university.domain.entity.ServiceStatus;
import org.jala.university.presentation.session.SessionManager;
import org.jala.university.presentation.session.UserMenuContext;
import org.jala.university.presentation.util.AlertHelper;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public final class ListServicesController extends BaseController implements Initializable {

    @FXML
    private TableView<ServiceDto> serviceTable;
    @FXML
    private TableColumn<ServiceDto, Integer> colId;
    @FXML
    private TableColumn<ServiceDto, String> colProvider;
    @FXML
    private TableColumn<ServiceDto, String> colType;
    @FXML
    private TableColumn<ServiceDto, String> colCountry;
    @FXML
    private TableColumn<ServiceDto, String> colRegion;
    @FXML
    private TableColumn<ServiceDto, String> colStatus;
    @FXML
    private TableColumn<ServiceDto, Boolean> colVerified;
    @FXML
    private TextField searchText;
    @FXML
    private ComboBox<String> comboBoxVerification;
    @FXML
    private ComboBox<String> comboBoxStatus;

    private final ServiceService serviceService = ServiceFactoryExternalPayment.serviceService();
    private final AccountFacade accountFacade = ServiceFactoryExternalPayment.accountFacade();

    public static ServiceDto selectedService;
    private UserDto currentUser;
    private AccountDto clientAccount;

    /**
     * Initializes the controller. If overridden, call super.initialize() first.
     *
     * @param location
     * @param resources
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProvider.setCellValueFactory(new PropertyValueFactory<>("providerName"));
        colType.setCellValueFactory(new PropertyValueFactory<>("serviceTypeName"));
        colCountry.setCellValueFactory(new PropertyValueFactory<>("country"));
        colRegion.setCellValueFactory(new PropertyValueFactory<>("region"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colVerified.setCellValueFactory(new PropertyValueFactory<>("verificationStatus"));
        setContext(getContext());

        initializeComboBoxes();
        loadServices();
    }

    /**
     * Injects context data into the controller.
     *
     * @param context
     */
    @Override
    public void setContext(ViewContext context) {
        super.setContext(context);
        this.currentUser = SessionManager.getCurrentUser();
        if (context instanceof UserMenuContext clientCtx) {
            this.currentUser = clientCtx.getUser();
            this.clientAccount = accountFacade.findByUser(currentUser);
        }
    }

    private void initializeComboBoxes() {
        comboBoxVerification.setItems(FXCollections.observableArrayList(
                "All", "Verified", "Not Verified"
        ));
        comboBoxVerification.setValue("All");

        List<String> serviceStatuses = serviceService.getAllServices().stream()
                .map(service -> service.getStatus().name())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        serviceStatuses.add(0, "All");
        comboBoxStatus.setItems(FXCollections.observableArrayList(serviceStatuses));
        comboBoxStatus.setValue("All");
    }

    private void loadServices() {
        List<ServiceDto> list = serviceService.getAllServices();
        serviceTable.setItems(FXCollections.observableArrayList(list));
    }

    private void loadServices(List<ServiceDto> services) {
        serviceTable.setItems(FXCollections.observableArrayList(services));
    }

    private void applyAllFilters() {
        String searchTerm = searchText.getText().trim();
        String selectedVerification = comboBoxVerification.getValue();
        String selectedStatus = comboBoxStatus.getValue();

        List<ServiceDto> filteredServices;

        if ((searchTerm.isEmpty() || searchTerm.equals(""))
                && (selectedVerification == null || selectedVerification.equals("All"))
                && (selectedStatus == null || selectedStatus.equals("All"))) {

            filteredServices = serviceService.getAllServices();
        } else {
            filteredServices = serviceService.getAllServices();

            if (!searchTerm.isEmpty()) {
                filteredServices = serviceService.getAllServicesOnlyCriteria(searchTerm);
            }

            if (selectedVerification != null && !selectedVerification.equals("All")) {
                if (selectedVerification.equals("Verified")) {
                    if (searchTerm.isEmpty()) {
                        filteredServices = serviceService.getVerifiedServices();
                    } else {
                        filteredServices = filteredServices.stream()
                                .filter(ServiceDto::isVerificationStatus)
                                .collect(Collectors.toList());
                    }
                } else {
                    filteredServices = filteredServices.stream()
                            .filter(service -> !service.isVerificationStatus())
                            .collect(Collectors.toList());
                }
            }

            if (selectedStatus != null && !selectedStatus.equals("All")) {
                try {
                    ServiceStatus status = ServiceStatus.valueOf(selectedStatus);
                    if (searchTerm.isEmpty() && (selectedVerification == null || selectedVerification.equals("All"))) {
                        filteredServices = serviceService.getServicesByStatus(status);
                    } else {
                        filteredServices = filteredServices.stream()
                                .filter(service -> service.getStatus().name().equals(selectedStatus))
                                .collect(Collectors.toList());
                    }
                } catch (IllegalArgumentException e) {
                    System.err.println("Not valid: " + selectedStatus);
                }
            }
        }

        loadServices(filteredServices);

        if (!searchTerm.isEmpty()) {
            searchText.clear();
        }
    }

    private Boolean convertVerificationFilter(String verificationValue) {
        if (verificationValue == null || verificationValue.equals("All")) {
            return null;
        }
        return verificationValue.equals("Verified");
    }

    public void onEditService() {
        selectedService = serviceTable.getSelectionModel().getSelectedItem();
        if (selectedService != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/edit-service.fxml"));
                Parent root = loader.load();

                ModifyServiceController modifyServiceController = loader.getController();
                modifyServiceController.setService(selectedService);
                modifyServiceController.setOnSaveCallback(this::loadServices);

                Stage dialog = new Stage();
                dialog.initOwner(serviceTable.getScene().getWindow());
                dialog.initModality(Modality.APPLICATION_MODAL);
                dialog.setTitle("Edit Service");
                dialog.setScene(new Scene(root));
                dialog.showAndWait();
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Error while trying to load Modify Service View.");
            } finally {
                serviceTable.refresh();
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Please select a service to edit.");
        }
    }

    public void onDeleteService() {
        selectedService = serviceTable.getSelectionModel().getSelectedItem();
        if (selectedService != null) {
            Optional<String> reasonOpt = AlertHelper.showTextConfirmation(
                    "Confirm Deletion",
                    "Are you sure you want to delete this service?",
                    "Enter the reason for deletion:"
            );

            if (reasonOpt.isPresent()) {
                String reason = reasonOpt.get().trim();

                if (reason.isEmpty()) {
                    AlertHelper.showStyledAlert(Alert.AlertType.WARNING,
                            "Warning",
                            null,
                            "You must provide a reason.");
                    return;
                }

                try {
                    serviceService.deleteService(selectedService.getId());

                    loadServices();
                    AlertHelper.showStyledAlert(Alert.AlertType.INFORMATION,
                            "Success",
                            null,
                            "Service deleted successfully.\nReason: " + reason);
                } catch (RuntimeException e) {
                    String errorMessage = e.getMessage();

                    if (errorMessage.contains("not found")) {
                        AlertHelper.showStyledAlert(Alert.AlertType.ERROR,
                                "Service Not Found",
                                null,
                                "The selected service could not be found.");
                    } else {
                        AlertHelper.showStyledAlert(Alert.AlertType.ERROR,
                                "Deletion Failed",
                                null,
                                "An error occurred while trying to delete the service:\n" + errorMessage);
                    }
                } catch (Exception e) {
                    AlertHelper.showStyledAlert(Alert.AlertType.ERROR,
                            "Unexpected Error",
                            null,
                            "An unexpected error occurred.");
                    e.printStackTrace();
                }
            }
        } else {
            AlertHelper.showStyledAlert(Alert.AlertType.WARNING,
                    "Warning",
                    null,
                    "Please select a service to delete.");
        }
    }

    public void txtKeyPressed(KeyEvent keyEvent) {
        if (keyEvent.getCode() == KeyCode.ENTER) {
            searchEvent();
        }
    }

    public void searchEvent() {
        applyAllFilters();
    }

    public void verificationComboboxEvent(ActionEvent actionEvent) {
        applyAllFilters();
    }

    public void statusComboboxEvent(ActionEvent actionEvent) {
        applyAllFilters();
    }

    private void showAlert(Alert.AlertType type, String message) {
        String title = switch (type) {
            case ERROR -> "Error";
            case WARNING -> "Warning";
            case INFORMATION -> "Info";
            default -> "Message";
        };
        AlertHelper.showStyledAlert(type, title, null, message);
    }
}
