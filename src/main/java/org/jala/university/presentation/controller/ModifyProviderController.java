package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import lombok.Setter;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.ProviderDto;
import org.jala.university.application.service.ProviderService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.domain.entity.ProviderStatus;
import org.jala.university.presentation.util.AlertHelper;

public final class ModifyProviderController extends BaseController {
    private final ProviderService providerService = ServiceFactoryExternalPayment.providerService();

    @FXML private TextField idField;
    @FXML private TextField providerField;
    @FXML private TextField entityField;
    @FXML private ComboBox<ProviderStatus> statusCombobox;

    private ProviderDto providerDto;
    @Setter
    private Runnable onSaveCallback;

    @FXML
    private void initialize() {
        statusCombobox.getItems().setAll(ProviderStatus.values());
    }

    public void setProvider(ProviderDto providerDto) {
        this.providerDto = providerDto;
        populateFields();
    }

    private void populateFields() {
        idField.setText(String.valueOf(providerDto.getId()));
        idField.setDisable(true);
        providerField.setText(providerDto.getName());
        entityField.setText(providerDto.getInstitutionName());
        statusCombobox.setValue(providerDto.getStatus());
    }

    @FXML
    private void onCancel() {
        ((Stage) providerField.getScene().getWindow()).close();
    }

    @FXML
    private void onSave() {
        try {
            providerDto.setName(providerField.getText());
            providerDto.setInstitutionName(entityField.getText());
            providerDto.setStatus(statusCombobox.getValue());

            boolean confirmed = AlertHelper.showConfirmation(
                    "Confirm Update",
                    "Are you sure you want to save the changes?",
                    "This will update the current provider."
            );

            if (!confirmed) {
                return;
            }

            providerService.updateProvider(providerDto);

            if (onSaveCallback != null) {
                onSaveCallback.run();
            }

            ((Stage) providerField.getScene().getWindow()).close();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Failed to update service. Please try again.\n" + e.getMessage());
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
