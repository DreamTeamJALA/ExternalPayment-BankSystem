package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.AccountDto;
import org.jala.university.application.dto.ServiceDto;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.service.ServiceService;
import org.jala.university.application.facade.AccountFacade;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.commons.presentation.ViewContext;
import org.jala.university.presentation.util.AlertHelper;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for displaying the service list.
 */
public final class ServiceSearchController extends BaseController implements Initializable {

    @FXML
    private VBox rootContainer;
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
    private TableColumn<ServiceDto, Void> colAction;

    private final ServiceService serviceService = ServiceFactoryExternalPayment.serviceService();
    private final AccountFacade accountFacade = ServiceFactoryExternalPayment.accountFacade();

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

        configureActionColumn();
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
        if (context instanceof ClientMenuContext clientCtx) {
            this.currentUser = clientCtx.getUser();
            this.clientAccount = accountFacade.findByUser(currentUser);
        }
    }

    private void loadServices() {
        List<ServiceDto> list = serviceService.getAllServices();
        serviceTable.setItems(FXCollections.observableArrayList(list));
    }

    private void configureActionColumn() {
        colAction.setCellFactory(new Callback<>() {
            @Override
            public TableCell<ServiceDto, Void> call(final TableColumn<ServiceDto, Void> param) {
                return new TableCell<>() {
                    private final Button btnViewRates = new Button("View Rates");

                    {
                        btnViewRates.getStyleClass().add("small-button");
                        btnViewRates.setOnAction(evt -> {
                            ServiceDto dto = getTableView().getItems().get(getIndex());
                            showRatesModal(dto);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        setGraphic(empty ? null : btnViewRates);
                    }
                };
            }
        });
    }

    private void showRatesModal(ServiceDto dto) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/view-rates.fxml")
            );
            Parent root = loader.load();

            ViewRatesController ctrl = loader.getController();
            ctrl.initPayment(dto, clientAccount, () -> {
                AccountDto updated = accountFacade.findById(clientAccount.getId());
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
}
