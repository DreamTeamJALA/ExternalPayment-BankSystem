package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.ServiceTypeDto;
import org.jala.university.application.service.ServiceTypeService;

/**
 * Controller for the modal to add a new service type.
 */
public final class AddServiceTypeController {

    @FXML
    private TextField newTypeField;

    @FXML
    private Label errorLabel;

    private final ServiceTypeService serviceTypeService = ServiceFactoryExternalPayment.serviceTypeService();

    /**
     * Saves a new ServiceType when "Save" is pressed.
     */
    @FXML
    public void onSaveType() {
        String name = newTypeField.getText().trim();
        if (name.isEmpty()) {
            errorLabel.setVisible(true);
            return;
        }

        ServiceTypeDto dto = ServiceTypeDto.builder()
                .name(name)
                .build();

        serviceTypeService.save(dto);

        closeWindow();
    }

    /**
     * Closes the modal without saving.
     */
    @FXML
    public void onCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) newTypeField.getScene().getWindow();
        stage.close();
    }
}
