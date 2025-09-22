package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import org.jala.university.application.dto.ProviderDto;
import org.jala.university.application.service.ProviderService;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.commons.presentation.BaseController;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Controller for displaying the list of providers and enabling their review.
 */
public class ListProvidersController extends BaseController {

    @FXML private TableView<ProviderDto> providersTable;
    @FXML private TableColumn<ProviderDto, Integer> idColumn;
    @FXML private TableColumn<ProviderDto, String> nameColumn;
    @FXML private TableColumn<ProviderDto, String> institutionColumn;
    @FXML private TableColumn<ProviderDto, String> statusColumn;
    @FXML private Button reviewBtn;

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

        // Load provider data
        ObservableList<ProviderDto> list = FXCollections.observableArrayList(providerService.getProviders());
        providersTable.setItems(list);

        // Configure row selection listener
        providersTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> reviewBtn.setDisable(newSel == null)
        );
        reviewBtn.setDisable(true);
    }

    /**
     * Opens the dialog to review documentation for the selected provider.
     */
    @FXML
    private void onReviewDocument() {
        ProviderDto selected = providersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/fxml/review-document.fxml")
                );
                Parent root = loader.load();

                ReviewDocumentController controller = loader.getController();
                String docPath = selected.getLegalDocumentation();

                // Pass data to review dialog
                controller.setData(
                        String.valueOf(selected.getId()),
                        selected.getName(),
                        selected.getInstitutionName(),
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
}
