package org.jala.university.presentation.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.collections.FXCollections;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.jala.university.application.dto.ProviderDto;
import org.jala.university.application.service.ProviderService;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.commons.presentation.BaseController;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.jala.university.presentation.util.AlertHelper;
import org.jala.university.domain.entity.ProviderStatus;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller for displaying the list of providers and enabling their review.
 */
public final class ListProvidersAdminController extends BaseController {

    @FXML private TableView<ProviderDto> providersTable;
    @FXML private TableColumn<ProviderDto, Integer> idColumn;
    @FXML private TableColumn<ProviderDto, String> nameColumn;
    @FXML private TableColumn<ProviderDto, String> institutionColumn;
    @FXML private TableColumn<ProviderDto, String> statusColumn;
    @FXML private Button reviewBtn;
    @FXML private TextField searchText;
    @FXML private ComboBox<String> comboBoxStatus;

    private final ProviderService providerService = ServiceFactoryExternalPayment.providerService();
    public static ProviderDto selectedProvider;

    /**
     * Initializes the providers table and configures listeners.
     */
    @FXML
    public void initialize() {
        // Configure column value bindings
        idColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        nameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        institutionColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getInstitutionName()));
        statusColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().toString()));

        loadProviders();

        // Configure row selection listener
        providersTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> reviewBtn.setDisable(newSel == null)
        );
        reviewBtn.setDisable(true);

        List<String> providerStatus = providerService.getProviders().stream()
                .map(providerDto -> providerDto.getStatus().name())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        providerStatus.add(0, "All");
        comboBoxStatus.setItems(FXCollections.observableArrayList(providerStatus));
        comboBoxStatus.setValue("All");
    }

    /**
     * Opens the dialog to review documentation for the selected provider.
     */
    @FXML
    private void onReviewDocument() {
        selectedProvider = providersTable.getSelectionModel().getSelectedItem();
        if (selectedProvider != null) {
            try {
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/fxml/review-document.fxml")
                );
                Parent root = loader.load();

                ReviewDocumentController controller = loader.getController();
                String docPath = selectedProvider.getLegalDocumentation();

                // Pass data to review dialog
                controller.setData(
                        String.valueOf(selectedProvider.getId()),
                        selectedProvider.getName(),
                        selectedProvider.getInstitutionName(),
                        docPath
                );

                // Configure dialog window
                Stage dialog = new Stage();
                dialog.setTitle("Document Validation");
                dialog.initModality(Modality.APPLICATION_MODAL);
                dialog.setScene(new Scene(root));
                dialog.showAndWait();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void loadProviders() {
        List<ProviderDto> list = providerService.getProviders();
        providersTable.setItems(FXCollections.observableArrayList(list));
    }

    private void loadProviders(List<ProviderDto> list) {
        providersTable.setItems((FXCollections.observableArrayList(list)));
    }

    private void applyAllFilters() {
        String searchTerm = searchText.getText().trim();
        String selectedStatus = comboBoxStatus.getValue();

        List<ProviderDto> filteredProviders;

        if ((searchTerm.isEmpty() || searchTerm.equals(""))
                && (selectedStatus == null || selectedStatus.equals("All"))) {

            filteredProviders = providerService.getProviders();
        } else {
            filteredProviders = providerService.getProviders();

            if (!searchTerm.isEmpty()) {
                filteredProviders = providerService.getAllProvidersOnlyCriteria(searchTerm);
            }

            if (selectedStatus != null && !selectedStatus.equals("All")) {
                try {
                    ProviderStatus status = ProviderStatus.valueOf(selectedStatus);
                    if (searchTerm.isEmpty()) {
                        filteredProviders = providerService.getProvidersByStatus(status);
                    } else {
                        filteredProviders = filteredProviders.stream()
                                .filter(providerDto -> providerDto.getStatus().name().equals(selectedStatus))
                                .collect(Collectors.toList());
                    }
                } catch (IllegalArgumentException e) {
                    System.err.println("Not valid: " + selectedStatus);
                }
            }
        }

        loadProviders(filteredProviders);

        if (!searchTerm.isEmpty()) {
            searchText.clear();
        }
    }

    public void searchEvent() {
        applyAllFilters();
    }

    public void statusComboboxEvent(ActionEvent actionEvent) {
        applyAllFilters();
    }

    public void txtKeyPressed(KeyEvent keyEvent) {
        if (keyEvent.getCode() == KeyCode.ENTER) {
            searchEvent();
        }
    }

    public void onEditProvider() {
        selectedProvider = providersTable.getSelectionModel().getSelectedItem();
        if (selectedProvider != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/edit-provider.fxml"));
                Parent root = loader.load();

                ModifyProviderController modifyProviderController = loader.getController();
                modifyProviderController.setProvider(selectedProvider);
                modifyProviderController.setOnSaveCallback(() -> loadProviders());

                Stage dialog = new Stage();
                dialog.initOwner(providersTable.getScene().getWindow());
                dialog.initModality(Modality.APPLICATION_MODAL);
                dialog.setTitle("Edit Provider");
                dialog.setScene(new Scene(root));
                dialog.showAndWait();
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Error while trying to load Modify Provider View.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Please select a provider to edit.");
        }
    }

    public void onDeleteProvider() {
        selectedProvider = providersTable.getSelectionModel().getSelectedItem();

        if (selectedProvider != null) {
            Optional<String> reasonOpt = AlertHelper.showTextConfirmation(
                    "Confirm Deletion",
                    "Are you sure you want to delete this provider?",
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
                    providerService.deleteProvider(selectedProvider.getId());

                    loadProviders();
                    AlertHelper.showStyledAlert(Alert.AlertType.INFORMATION,
                            "Success",
                            null,
                            "Provider deleted successfully.\nReason: " + reason);
                } catch (RuntimeException e) {
                    String errorMessage = e.getMessage();

                    if (errorMessage.contains("active services")) {
                        AlertHelper.showStyledAlert(Alert.AlertType.ERROR,
                                "Cannot Delete Provider",
                                "Provider has active services",
                                "This provider cannot be deleted because it has active services associated. "
                                        + "Please deactivate all services first, then try again.\n\n"
                                        + "Provider: " + selectedProvider.getName());
                    } else if (errorMessage.contains("not found")) {
                        AlertHelper.showStyledAlert(Alert.AlertType.ERROR,
                                "Provider Not Found",
                                null,
                                "The selected provider could not be found.");
                    } else {
                        AlertHelper.showStyledAlert(Alert.AlertType.ERROR,
                                "Deletion Failed",
                                null,
                                "An error occurred while trying to delete the provider:\n" + errorMessage);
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
                    "Please select a provider to delete.");
        }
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
