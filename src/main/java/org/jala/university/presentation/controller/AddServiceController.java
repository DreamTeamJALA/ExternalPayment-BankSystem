package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.ProviderDto;
import org.jala.university.application.dto.ServiceDto;
import org.jala.university.application.dto.ServiceTypeDto;
import org.jala.university.application.service.ProviderService;
import org.jala.university.application.service.ServiceService;
import org.jala.university.application.service.ServiceTypeService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.domain.entity.ServiceStatus;
import org.jala.university.presentation.util.AlertHelper;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Controller for adding new services.
 */
public class AddServiceController extends BaseController {
    private static final int MIN_SERVICE_ID = 1000;
    private static final int MAX_SERVICE_ID = 9000;
    private static final String SERVICE_ID_PREFIX = "SRV-";

    @FXML
    private TextField idField;
    @FXML
    private ComboBox<ProviderDto> providerCombo;
    @FXML
    private ComboBox<ServiceTypeDto> serviceTypeCombo;
    @FXML
    private ComboBox<String> categoryCombo;
    @FXML
    private ComboBox<String> countryCombo;
    @FXML
    private ComboBox<String> regionCombo;
    @FXML
    private TextField ratesField;
    @FXML
    private CheckBox verificationCheck;

    @FXML
    private Label providerNameError;
    @FXML
    private Label categoryError;
    @FXML
    private Label countryError;
    @FXML
    private Label regionError;
    @FXML
    private Label serviceTypeError;

    private final ProviderService providerService = ServiceFactoryExternalPayment.providerService();
    private final ServiceTypeService serviceTypeService = ServiceFactoryExternalPayment.serviceTypeService();
    private final ServiceService serviceService = ServiceFactoryExternalPayment.serviceService();

    /**
     * Initializes the controller.
     */
    @FXML
    private void initialize() {
        idField.setText(generateServiceId());
        idField.setEditable(false);

        providerNameError.setVisible(false);
        categoryError.setVisible(false);
        countryError.setVisible(false);
        regionError.setVisible(false);
        serviceTypeError.setVisible(false);

        providerCombo.setItems(FXCollections.observableArrayList(providerService.getProviders()));
        providerCombo.setConverter(new StringConverter<ProviderDto>() {
            @Override
            public String toString(final ProviderDto provider) {
                return provider != null ? provider.getName() : "";
            }

            @Override
            public ProviderDto fromString(final String string) {
                return null;
            }
        });

        categoryCombo.setItems(FXCollections.observableArrayList(
                "Basic Services", "Digital Services", "Urban Services",
                "Recurring Services", "Event-based Services", "Other"
        ));

        countryCombo.setItems(FXCollections.observableArrayList(
                "Mexico", "Colombia", "Bolivia", "Argentina"
        ));

        Map<String, List<String>> regionsByCountry = new HashMap<>();
        regionsByCountry.put("Mexico", List.of(
                "Aguascalientes", "Baja California", "Baja California Sur", "Campeche",
                "Chiapas", "Chihuahua", "Coahuila", "Colima", "Durango", "State of Mexico",
                "Guanajuato", "Guerrero", "Hidalgo", "Jalisco", "Michoacán", "Morelos",
                "Nayarit", "Nuevo León", "Oaxaca", "Puebla", "Querétaro", "Quintana Roo",
                "San Luis Potosí", "Sinaloa", "Sonora", "Tabasco", "Tamaulipas",
                "Tlaxcala", "Veracruz", "Yucatán", "Zacatecas", "Mexico City"
        ));
        regionsByCountry.put("Colombia", List.of(
                "Amazonas", "Antioquia", "Arauca", "Atlántico", "Bolívar", "Boyacá", "Caldas",
                "Caquetá", "Casanare", "Cauca", "Cesar", "Chocó", "Córdoba", "Cundinamarca",
                "Guainía", "Guaviare", "Huila", "La Guajira", "Magdalena", "Meta", "Nariño",
                "Norte de Santander", "Putumayo", "Quindío", "Risaralda", "San Andrés y Providencia",
                "Santander", "Sucre", "Tolima", "Valle del Cauca", "Vaupés", "Vichada", "Bogotá"
        ));
        regionsByCountry.put("Bolivia", List.of(
                "Beni", "Chuquisaca", "Cochabamba", "La Paz", "Oruro", "Pando",
                "Potosí", "Santa Cruz", "Tarija"
        ));
        regionsByCountry.put("Argentina", List.of(
                "Buenos Aires", "Catamarca", "Chaco", "Chubut", "Córdoba", "Corrientes",
                "Entre Ríos", "Formosa", "Jujuy", "La Pampa", "La Rioja", "Mendoza", "Misiones",
                "Neuquén", "Río Negro", "Salta", "San Juan", "San Luis", "Santa Cruz",
                "Santa Fe", "Santiago del Estero", "Tierra del Fuego", "Tucumán"
        ));

        countryCombo.setOnAction(evt -> {
            String country = countryCombo.getValue();
            if (country != null) {
                List<String> regions = regionsByCountry.getOrDefault(country, Collections.emptyList());
                regionCombo.setItems(FXCollections.observableArrayList(regions));
            }
        });

        serviceTypeCombo.setItems(FXCollections.observableArrayList(serviceTypeService.getServiceTypes()));
        serviceTypeCombo.setConverter(new StringConverter<ServiceTypeDto>() {
            @Override
            public String toString(final ServiceTypeDto type) {
                return type != null ? type.getName() : "";
            }

            @Override
            public ServiceTypeDto fromString(final String string) {
                return null;
            }
        });
    }

    /**
     * Saves a new service when the "Save Service" button is pressed.
     *
     * @param actionEvent
     */
    @FXML
    public void onSave(final ActionEvent actionEvent) {
        clearErrors();
        boolean valid = validateForm();
        if (!valid) {
            return;
        }

        boolean isVerified = verificationCheck.isSelected();
        ServiceStatus status = isVerified ? ServiceStatus.APPROVED : ServiceStatus.PENDING;

        ServiceDto dto = ServiceDto.builder()
                .region(regionCombo.getValue())
                .country(countryCombo.getValue())
                .verificationStatus(verificationCheck.isSelected())
                .status(status)
                .providerId(providerCombo.getValue().getId())
                .serviceTypeId(serviceTypeCombo.getValue().getId())
                .rates(ratesField.getText().trim())
                .build();

        try {
            serviceService.createService(dto);
            AlertHelper.showStyledAlert(
                    Alert.AlertType.INFORMATION,
                    "Service Saved",
                    null,
                    "The service has been saved successfully."
            );
            resetForm();
        } catch (Exception e) {
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    null,
                    e.getMessage()
            );
        }
    }

    /**
     * Cancels the operation and returns to the main view.
     *
     * @param actionEvent
     */
    @FXML
    public void onCancel(final ActionEvent actionEvent) {
        resetForm();
    }

    /**
     * Opens a dialog to add a new service type.
     */
    @FXML
    public void onAddServiceType() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/add-service-type.fxml")
            );
            Parent root = loader.load();

            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setScene(new Scene(root));
            dialog.showAndWait();

            serviceTypeCombo.setItems(FXCollections.observableArrayList(serviceTypeService.getServiceTypes()));

        } catch (Exception ex) {
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    null,
                    "No se pudo abrir el diálogo: " + ex.getMessage()
            );
        }
    }

    private boolean validateForm() {
        boolean valid = true;
        if (providerCombo.getValue() == null) {
            providerNameError.setText("You must select a provider");
            providerNameError.setVisible(true);
            valid = false;
        }
        if (categoryCombo.getValue() == null || categoryCombo.getValue().isBlank()) {
            categoryError.setText("Category is required");
            categoryError.setVisible(true);
            valid = false;
        }
        if (countryCombo.getValue() == null || countryCombo.getValue().isBlank()) {
            countryError.setText("Country is required");
            countryError.setVisible(true);
            valid = false;
        }
        if (regionCombo.getValue() == null || regionCombo.getValue().isBlank()) {
            regionError.setText("Region is required");
            regionError.setVisible(true);
            valid = false;
        }
        if (serviceTypeCombo.getValue() == null) {
            serviceTypeError.setText("You must select a service type");
            serviceTypeError.setVisible(true);
            valid = false;
        }
        return valid;
    }

    private void clearErrors() {
        providerNameError.setVisible(false);
        categoryError.setVisible(false);
        countryError.setVisible(false);
        regionError.setVisible(false);
        serviceTypeError.setVisible(false);
    }

    private void resetForm() {
        idField.setText(generateServiceId());
        providerCombo.getSelectionModel().clearSelection();
        categoryCombo.getSelectionModel().clearSelection();
        countryCombo.getSelectionModel().clearSelection();
        regionCombo.getSelectionModel().clearSelection();
        serviceTypeCombo.getSelectionModel().clearSelection();
        ratesField.clear();
        verificationCheck.setSelected(false);
        clearErrors();
    }

    /**
     * Generates a unique ID for the service.
     *
     * @return The generated ID in "SRV-XXXX" format.
     */
    private String generateServiceId() {
        int num = new Random().nextInt(MAX_SERVICE_ID - MIN_SERVICE_ID) + MIN_SERVICE_ID;
        return SERVICE_ID_PREFIX + num;
    }
}
