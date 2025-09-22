package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import lombok.Setter;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.ServiceDto;
import org.jala.university.application.dto.ServiceTypeDto;
import org.jala.university.application.service.ServiceService;
import org.jala.university.application.service.ServiceTypeService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.domain.entity.ServiceStatus;
import org.jala.university.presentation.util.AlertHelper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModifyServiceController extends BaseController {

    private final ServiceService serviceService = ServiceFactoryExternalPayment.serviceService();
    private final ServiceTypeService serviceTypeService = ServiceFactoryExternalPayment.serviceTypeService();


    @FXML private TextField serviceIdField;
    @FXML private TextField providerField;
    @FXML private ComboBox<ServiceTypeDto> serviceTypeCombobox;
    @FXML private ComboBox<ServiceStatus> statusCombobox;
    @FXML private ComboBox<String> countryCombobox;
    @FXML private ComboBox<String> regionCombobox;
    @FXML private CheckBox verificationCheck;

    private ServiceDto service;
    @Setter
    private Runnable onSaveCallback;

    @FXML
    private void initialize() {
        statusCombobox.getItems().setAll(ServiceStatus.values());
        serviceTypeCombobox.setItems(FXCollections.observableArrayList(serviceTypeService.getServiceTypes()));
        serviceTypeCombobox.setConverter(new StringConverter<>() {
            @Override
            public String toString(ServiceTypeDto type) {
                return type != null ? type.getName() : "";
            }

            @Override
            public ServiceTypeDto fromString(String string) {
                return null;
            }
        });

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

        countryCombobox.setOnAction(evt -> {
            String country = countryCombobox.getValue();
            if (country != null) {
                List<String> regions = regionsByCountry.getOrDefault(country, List.of());
                regionCombobox.setItems(FXCollections.observableArrayList(regions));
            }
        });
    }

    public void setService(ServiceDto service) {
        this.service = service;
        populateFields();
    }

    private void populateFields() {
        String serviceId = String.valueOf(service.getId());

        serviceIdField.setText("SRV-000" + serviceId);
        serviceIdField.setDisable(true);
        providerField.setText(service.getProviderName());
        providerField.setDisable(true);

        for (ServiceTypeDto st : serviceTypeCombobox.getItems()) {
            if (st.getName().equals(service.getServiceTypeName())) {
                serviceTypeCombobox.setValue(st);
                break;
            }
        }

        statusCombobox.setValue(service.getStatus());
        countryCombobox.setValue(service.getCountry());
        countryCombobox.setDisable(true);
        countryCombobox.getOnAction().handle(null);
        regionCombobox.setValue(service.getRegion());

        verificationCheck.setSelected(Boolean.TRUE.equals(service.isVerificationStatus()));
    }

    public void onCancel() {
        ((Stage) providerField.getScene().getWindow()).close();
    }

    public void onSave() {
        try {
            ServiceTypeDto selectedType = serviceTypeCombobox.getValue();

            if (selectedType == null) {
                showAlert(Alert.AlertType.ERROR, "You must select a service type.");
                return;
            }

            service.setServiceTypeId(selectedType.getId());
            service.setRegion(regionCombobox.getValue());

            if (statusCombobox.getValue().equals(ServiceStatus.REJECTED) && verificationCheck.isSelected()) {
                showAlert(Alert.AlertType.ERROR, "Rejected Services can't be verified.");
                return;
            } else if (statusCombobox.getValue().equals(ServiceStatus.PENDING) && verificationCheck.isSelected()) {
                showAlert(Alert.AlertType.ERROR, "Pending Services can't be verified.");
                return;
            }

            service.setStatus(statusCombobox.getValue());
            service.setVerificationStatus(verificationCheck.isSelected());
            serviceService.updateService(service);

            boolean confirmed = AlertHelper.showConfirmation(
                    "Confirm Update",
                    "Are you sure you want to save the changes?",
                    "This will update the current service."
            );

            if (!confirmed) {
                return;
            }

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
