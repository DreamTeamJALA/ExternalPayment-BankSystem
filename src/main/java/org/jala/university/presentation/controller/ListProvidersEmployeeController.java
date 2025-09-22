package org.jala.university.presentation.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.ProviderDto;
import org.jala.university.application.service.ProviderService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.domain.entity.ProviderStatus;

import java.util.List;
import java.util.stream.Collectors;

public class ListProvidersEmployeeController extends BaseController {

    @FXML private TableView<ProviderDto> providersTable;
    @FXML private TableColumn<ProviderDto, Integer> idColumn;
    @FXML private TableColumn<ProviderDto, String> nameColumn;
    @FXML private TableColumn<ProviderDto, String> institutionColumn;
    @FXML private TableColumn<ProviderDto, String> statusColumn;
    @FXML private TextField searchText;
    @FXML private ComboBox<String> comboBoxStatus;

    private final ProviderService providerService = ServiceFactoryExternalPayment.providerService();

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

        List<String> providerStatus = providerService.getProviders().stream()
                .map(providerDto -> providerDto.getStatus().name())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        providerStatus.add(0, "All");
        comboBoxStatus.setItems(FXCollections.observableArrayList());
        comboBoxStatus.setValue("All");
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

    public final void searchEvent() {
        applyAllFilters();
    }

    public final void statusComboboxEvent(ActionEvent actionEvent) {
        applyAllFilters();
    }

    public final void txtKeyPressed(KeyEvent keyEvent) {
        if (keyEvent.getCode() == KeyCode.ENTER) {
            searchEvent();
        }
    }
}
