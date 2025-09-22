package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import java.util.List;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.ProviderDto;
import org.jala.university.application.dto.ServiceTypeDto;
import org.jala.university.application.service.ProviderService;
import org.jala.university.application.service.ServiceTypeService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.domain.entity.ProviderStatus;
import org.jala.university.presentation.util.AlertHelper;

import java.io.File;
import java.time.LocalDateTime;

@RequiredArgsConstructor
public final class AddProviderController extends BaseController {

    public AddProviderController() {
        this.providerService = ServiceFactoryExternalPayment.providerService();
        this.serviceTypeService = ServiceFactoryExternalPayment.serviceTypeService();
    }

    @FXML
    private TextField nameField;

    @FXML
    private TextField institutionField;

    @FXML
    private ComboBox<String> statusComboBox;

    @FXML
    private ComboBox<ServiceTypeDto> serviceTypeComboBox;

    @FXML
    private TextField legalDocumentationField;

    @FXML
    private Button browseLegalDocButton;

    @FXML
    private Button addServiceTypeButton;

    private final ProviderService providerService;
    private final ServiceTypeService serviceTypeService;


    /**
     * Initializes the controller. Called automatically after the FXML is loaded.
     */
    @FXML
    public void initialize() {
        statusComboBox.getItems().setAll(
                Arrays.stream(ProviderStatus.values())
                        .map(Enum::name)
                        .toList()
        );

        List<ServiceTypeDto> types = serviceTypeService.getServiceTypes();
        serviceTypeComboBox.getItems().setAll(types);

        serviceTypeComboBox.setConverter(new StringConverter<ServiceTypeDto>() {
            @Override
            public String toString(ServiceTypeDto type) {
                return type != null ? type.getName() : "";
            }

            @Override
            public ServiceTypeDto fromString(String string) {
                return null;
            }
        });

        if (!types.isEmpty()) {
            serviceTypeComboBox.getSelectionModel().selectFirst();
        }
    }


    @FXML
    public void onSaveProvider() {
        if (nameField.getText().isEmpty()
                || institutionField.getText().isEmpty()
                || statusComboBox.getValue() == null
                || serviceTypeComboBox.getValue() == null) {
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Validation Error",
                    "Missing Required Fields",
                    "Please complete all required fields."
            );
            return;
        }

        try {
            ServiceTypeDto selectedType = serviceTypeComboBox.getValue();

            ProviderDto provider = new ProviderDto();
            provider.setName(nameField.getText().trim());
            provider.setInstitutionName(institutionField.getText().trim());
            provider.setStatus(ProviderStatus.valueOf(statusComboBox.getValue()));
            provider.setServiceType(selectedType);
            provider.setCreatedAt(LocalDateTime.now());

            String docPath = legalDocumentationField.getText().trim();
            if (!docPath.isEmpty()) {
                provider.setLegalDocumentation(docPath);
            }

            providerService.saveProvider(provider);
            AlertHelper.showStyledAlert(
                    Alert.AlertType.INFORMATION,
                    "Success",
                    "Provider Saved",
                    "The provider has been saved successfully."
            );
            onCleanForm();
        } catch (Exception e) {
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    "Failed to Save Provider",
                    e.getMessage()
            );
            e.printStackTrace();
        }
    }

    @FXML
    public void onCancelProvider() {
        onCleanForm();
    }

    @FXML
    public void onCleanForm() {
        nameField.clear();
        institutionField.clear();
        statusComboBox.getSelectionModel().clearSelection();
        serviceTypeComboBox.getSelectionModel().clearSelection();
        legalDocumentationField.clear();
    }

    @FXML
    public void onBrowseLegalDoc() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Legal Document");

        String userHome = System.getProperty("user.home");
        chooser.setInitialDirectory(new File(userHome));

        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("PDF, DOCX, TXT", "*.pdf", "*.docx", "*.txt"),
                new FileChooser.ExtensionFilter("All files", "*.*")
        );

        try {
            Stage stage = (Stage) nameField.getScene().getWindow();
            File selectedFile = chooser.showOpenDialog(stage);

            if (selectedFile != null) {
                String absolutePath = selectedFile.getAbsolutePath();

                legalDocumentationField.setText(absolutePath);

                if (!selectedFile.canRead()) {
                    AlertHelper.showStyledAlert(
                            Alert.AlertType.WARNING,
                            "Permission Issue",
                            null,
                            "The selected file cannot be read. Please check permissions."
                    );
                }
            }
        } catch (Exception e) {
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    null,
                    "An error occurred while selecting the file: " + e.getMessage()
            );
        }
    }

    @FXML
    public void onAddServiceType() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/add-service-type.fxml")
            );
            Parent root = loader.load();

            Stage dialog = new Stage();
            Stage owner = (Stage) nameField.getScene().getWindow();
            dialog.initOwner(owner);
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Add Service Type");
            dialog.setScene(new Scene(root));
            dialog.showAndWait();

            serviceTypeComboBox.getItems().setAll(serviceTypeService.getServiceTypes());
        } catch (Exception ex) {
            ex.printStackTrace();
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    "Could not open dialog",
                    ex.getMessage()
            );
        }
    }
}
