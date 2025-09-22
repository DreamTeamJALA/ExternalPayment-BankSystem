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
import javafx.util.Callback;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.AccountDto;
import org.jala.university.application.dto.ServiceDto;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.service.ServiceService;
import org.jala.university.application.dto.*;
import org.jala.university.application.service.ServiceTypeService;
import org.jala.university.application.service.FavoriteServiceService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.presentation.session.SessionManager;
import org.jala.university.presentation.util.AlertHelper;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for displaying the service list with favorites functionality.
 */
public final class ServiceSearchClientController extends BaseController implements Initializable {

    @FXML
    private TableView<ServiceDto> serviceTable;
    @FXML
    private TableColumn<ProviderDto, String> colProvider;
    @FXML
    private TableColumn<ServiceTypeDto, String> colType;
    @FXML
    private TableColumn<ServiceDto, String> colCountry;
    @FXML
    private TableColumn<ServiceDto, String> colRegion;
    @FXML
    private TableColumn<ServiceDto, Void> colAction;
    @FXML
    private TextField searchText;
    @FXML
    private ComboBox<String> comboBoxType;

    private final ServiceService serviceService = ServiceFactoryExternalPayment.serviceService();
    private final ServiceTypeService serviceTypeService = ServiceFactoryExternalPayment.serviceTypeService();
    private final FavoriteServiceService favoriteServiceService =
            ServiceFactoryExternalPayment.favoriteServiceService();

    private UserDto currentUser;
    private AccountDto clientAccount;
    private final List<String> typeServiceList = serviceTypeService.getServiceTypeNames();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colProvider.setCellValueFactory(new PropertyValueFactory<>("providerName"));
        colType.setCellValueFactory(new PropertyValueFactory<>("serviceTypeName"));
        colCountry.setCellValueFactory(new PropertyValueFactory<>("country"));
        colRegion.setCellValueFactory(new PropertyValueFactory<>("region"));
        comboBoxType.getItems().addAll(serviceTypeService.getServiceTypeNames());
        typeServiceList.add(0, "All");
        comboBoxType.getItems().addAll(typeServiceList);
        currentUser = SessionManager.getCurrentUser();
        clientAccount = SessionManager.getCurrentAccount();

        configureActionColumn();
        loadServices();
    }

    /**
     * Triggers search when user presses ENTER in the text field.
     *
     * @param keyEvent keyboard event detected in the text field.
     */
    public void txtKeyPressed(KeyEvent keyEvent) {
        if (keyEvent.getCode() == KeyCode.ENTER) {
            searchEvent();
        }
    }

    /**
     * Text search logic.
     */
    public void searchEvent() {
        configureActionColumn();
        if (searchText.getText().isEmpty()) {
            loadServices();
            comboBoxType.setValue("All");
        } else {
            loadServices(serviceService.onlyServiceToClientByCriteria(searchText.getText()));
            searchText.clear();
        }
    }

    /**
     * Filters by type from the comboBox.
     *
     * @param actionEvent action event generated when selecting an item in the comboBox.
     */
    public void typeComboboxEvent(ActionEvent actionEvent) {
        if (actionEvent.getSource().equals(comboBoxType)) {
            loadServices(serviceService.getFilterServiceTipe(comboBoxType.getValue()));
        }
    }

    private void loadServices() {
        List<ServiceDto> list = serviceService.onlyServiceToClient();
        serviceTable.setItems(FXCollections.observableArrayList(list));
    }

    private void loadServices(List<ServiceDto> services) {
        serviceTable.setItems(FXCollections.observableArrayList(services));
    }

    private void configureActionColumn() {
        colAction.setCellFactory(new Callback<>() {
            @Override
            public TableCell<ServiceDto, Void> call(final TableColumn<ServiceDto, Void> param) {
                return new TableCell<>() {
                    private final Button btnViewRates = new Button("View Rates");
                    private final Button btnFavorite = new Button();

                    {
                        btnViewRates.getStyleClass().add("small-button");
                        btnViewRates.setOnAction(evt -> {
                            ServiceDto dto = getTableView().getItems().get(getIndex());
                            showRatesModal(dto);
                        });

                        btnFavorite.getStyleClass().addAll("button-favorite", "favorite-button");
                        btnFavorite.setOnAction(evt -> {
                            ServiceDto dto = getTableView().getItems().get(getIndex());
                            toggleFavorite(dto);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || currentUser == null) {
                            setGraphic(null);
                        } else {
                            ServiceDto dto = getTableView().getItems().get(getIndex());
                            updateFavoriteButton(dto);

                            javafx.scene.layout.HBox buttonBox = new javafx.scene.layout.HBox();
                            buttonBox.getChildren().addAll(btnViewRates, btnFavorite);
                            buttonBox.setAlignment(javafx.geometry.Pos.CENTER);

                            setGraphic(buttonBox);
                        }
                    }

                    private void updateFavoriteButton(ServiceDto dto) {
                        if (currentUser != null && dto != null) {
                            boolean isFavorite = favoriteServiceService.isFavorite(currentUser.getId(), dto.getId());
                            if (isFavorite) {
                                btnFavorite.setText("❤");
                                btnFavorite.setStyle("-fx-text-fill: red;");
                                btnFavorite.getStyleClass().remove("favorite-empty");
                                btnFavorite.getStyleClass().add("favorite-filled");
                            } else {
                                btnFavorite.setText("♡");
                                btnFavorite.setStyle("-fx-text-fill: gray;");
                                btnFavorite.getStyleClass().remove("favorite-filled");
                                btnFavorite.getStyleClass().add("favorite-empty");
                            }
                        }
                    }
                };
            }
        });
    }

    /**
     * Toggles the favorite status of a service for the current user.
     *
     * @param dto The service to toggle favorite status for.
     */
    private void toggleFavorite(ServiceDto dto) {
        if (currentUser == null) {
            AlertHelper.showStyledAlert(
                    Alert.AlertType.WARNING,
                    "Warning",
                    null,
                    "You must be logged in to add favorites."
            );
            return;
        }

        try {
            boolean isFavorite = favoriteServiceService.isFavorite(currentUser.getId(), dto.getId());

            if (isFavorite) {
                favoriteServiceService.removeFavorite(currentUser.getId(), dto.getId());
                AlertHelper.showStyledAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        null,
                        "Service removed from favorites successfully."
                );
            } else {
                favoriteServiceService.addFavorite(currentUser.getId(), dto.getId());
                AlertHelper.showStyledAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        null,
                        "Service added to favorites successfully."
                );
            }

            serviceTable.refresh();

        } catch (Exception e) {
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    null,
                    "Could not update favorite status: " + e.getMessage()
            );
        }
    }

    /**
     * Opens a modal to view service rates and, when accepting a payment,
     * updates the client's account in the main menu.
     *
     * @param dto The selected service.
     */
    private void showRatesModal(ServiceDto dto) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/view-rates.fxml")
            );
            Parent root = loader.load();

            ViewRatesController ctrl = loader.getController();
            ctrl.initPayment(dto, clientAccount, () -> {
                AccountDto updated = SessionManager.getCurrentAccount();
                ClientMenuController.instance.updateAccount(updated);
                ClientMenuController.instance.onHome();
            });

            Stage dialog = new Stage();
            dialog.initOwner(serviceTable.getScene().getWindow());
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Rates - Service " + dto.getId());
            dialog.setScene(new Scene(root));
            dialog.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    null,
                    "Could not open the rates modal."
            );
        }
    }

    /**
     * Method to refresh favorites when returning from other views.
     */
    public void refreshFavorites() {
        serviceTable.refresh();
    }
}
