package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.FavoriteServiceDto;
import org.jala.university.application.dto.ServiceDto;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.service.FavoriteServiceService;
import org.jala.university.application.service.ServiceTypeService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.commons.presentation.ViewContext;
import org.jala.university.presentation.session.SessionManager;
import org.jala.university.presentation.session.UserMenuContext;
import org.jala.university.presentation.util.AlertHelper;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class FavoriteServicesController extends BaseController implements Initializable {

    @FXML
    private TableView<ServiceDto> favoriteTable;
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
    private TextField searchText;
    @FXML
    private ComboBox<String> comboBoxType;

    private final FavoriteServiceService favoriteService = ServiceFactoryExternalPayment.favoriteServiceService();
    private final ServiceTypeService serviceTypeService = ServiceFactoryExternalPayment.serviceTypeService();
    private UserDto currentUser;
    private List<ServiceDto> allFavorites;

    @Override
    public final void initialize(URL location, ResourceBundle resources) {
        colProvider.setCellValueFactory(new PropertyValueFactory<>("providerName"));
        colType.setCellValueFactory(new PropertyValueFactory<>("serviceTypeName"));
        colCountry.setCellValueFactory(new PropertyValueFactory<>("country"));
        colRegion.setCellValueFactory(new PropertyValueFactory<>("region"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        comboBoxType.getItems().addAll(serviceTypeService.getServiceTypeNames());
        comboBoxType.getItems().add(0, "All");
        comboBoxType.setValue("All");
        // Get current user from session
        currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) {
            showAlert(Alert.AlertType.ERROR, "No user is currently logged in");
            return;
        }
        // Load favorites
        loadFavoriteServices();
    }

    @Override
    public final void setContext(ViewContext context) {
        super.setContext(context);
        if (context instanceof UserMenuContext clientCtx) {
            currentUser = clientCtx.getUser();
            if (currentUser != null) {
                loadFavoriteServices();
            }
        }
    }

    private void loadFavoriteServices() {
        if (currentUser == null) {
            showAlert(Alert.AlertType.ERROR, "No user is currently logged in");
            return;
        }

        try {
            List<FavoriteServiceDto> favorites = favoriteService.getFavoriteServices(currentUser);
            allFavorites = favorites.stream()
                    .map(FavoriteServiceDto::getService)
                    .collect(Collectors.toList());
            favoriteTable.setItems(FXCollections.observableArrayList(allFavorites));
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error loading favorites: " + e.getMessage());
        }
    }

    @FXML
    public final void txtKeyPressed(KeyEvent keyEvent) {
        if (keyEvent.getCode() == KeyCode.ENTER) {
            searchEvent();
        }
    }

    @FXML
    public final void searchEvent() {
        String searchCriteria = searchText.getText().toLowerCase().trim();
        String selectedType = comboBoxType.getValue();

        List<ServiceDto> filteredServices = allFavorites.stream()
                .filter(service ->
                        (searchCriteria.isEmpty()
                            || service.getProviderName().toLowerCase().contains(searchCriteria)
                            || service.getCountry().toLowerCase().contains(searchCriteria)
                            || service.getRegion().toLowerCase().contains(searchCriteria))
                            && (selectedType.equals("All")
                            || service.getServiceTypeName().equals(selectedType)))
                .collect(Collectors.toList());

        favoriteTable.setItems(FXCollections.observableArrayList(filteredServices));
        searchText.clear();
    }

    @FXML
    public final void typeComboboxEvent() {
        searchEvent();
    }

    @FXML
    private void onRemoveFromFavorites() {
        ServiceDto selectedService = favoriteTable.getSelectionModel().getSelectedItem();
        if (selectedService != null) {
            try {
                favoriteService.removeFavorite(currentUser.getId(), selectedService.getId());
                loadFavoriteServices();
                showAlert(Alert.AlertType.INFORMATION, "Service removed from favorites");
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Error removing favorite: " + e.getMessage());
            }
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
