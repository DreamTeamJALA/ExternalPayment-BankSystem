package org.jala.university.presentation.controller;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.PaymentRequestDto;
import org.jala.university.application.dto.ServiceDto;
import org.jala.university.application.facade.AccountFacade;
import org.jala.university.application.facade.PaymentFacade;
import org.jala.university.presentation.util.AlertHelper;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Controller for the "View Rates" modal and rates loading flow.
 */
public final class ViewRatesController {

    @FXML
    private Label lblService;
    @FXML
    private TableView<RateItem> ratesTable;
    @FXML
    private TableColumn<RateItem, String> colType;
    @FXML
    private TableColumn<RateItem, String> colName;
    @FXML
    private TableColumn<RateItem, Double> colCost;
    @FXML
    private TableColumn<RateItem, String> colCurrency;
    @FXML
    private TableColumn<RateItem, String> colDetails;
    @FXML
    private TableColumn<RateItem, Boolean> colSelect;
    @FXML
    private Label lblTotal;
    @FXML
    private Button btnPay;

    private final AccountFacade accountFacade = ServiceFactoryExternalPayment.accountFacade();
    private final PaymentFacade paymentFacade = ServiceFactoryExternalPayment.paymentFacade();

    private ServiceDto serviceDto;
    private PaymentRequestDto.RateItemDto userRateDto;
    private org.jala.university.application.dto.AccountDto userAccount;
    private org.jala.university.application.dto.AccountDto providerAccount;
    private Runnable onSuccess;
    private final ObservableList<RateItem> itemList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        ratesTable.setEditable(true);

        colType.setCellValueFactory(d -> d.getValue().typeProperty());
        colName.setCellValueFactory(d -> d.getValue().nameProperty());
        colCost.setCellValueFactory(d -> d.getValue().costProperty().asObject());
        colCurrency.setCellValueFactory(d -> d.getValue().currencyProperty());
        colDetails.setCellValueFactory(d -> d.getValue().detailsProperty());

        colSelect.setCellValueFactory(d -> d.getValue().selectedProperty());
        colSelect.setCellFactory(CheckBoxTableCell.forTableColumn(colSelect));
        colSelect.setEditable(true);

        btnPay.setOnAction(evt -> onPayClicked());
    }

    /**
     * Initializes the rates dialog.
     *
     * @param dto         ServiceDto (contains rates in JSON)
     * @param userAccount explicitly passed from parent controller
     * @param onSuccess   callback to update menu when payment completes
     */
    public void initPayment(ServiceDto dto,
                            org.jala.university.application.dto.AccountDto userAccount,
                            Runnable onSuccess) {
        this.serviceDto = dto;
        this.userAccount = userAccount;
        this.onSuccess = onSuccess;

        org.jala.university.application.dto.ProviderDto provider = ServiceFactoryExternalPayment
                .providerService()
                .getProviders().stream()
                .filter(p -> p.getId().equals(dto.getProviderId()))
                .findFirst().orElseThrow();
        this.providerAccount = accountFacade.findById(bytesToUUID(provider.getAccountId()));

        lblService.setText(String.format(
                "Service #%d – %s [%s]",
                dto.getId(), dto.getProviderName(), dto.getServiceTypeName()
        ));
        loadRatesFromJson(dto.getRates());
    }

    private void loadRatesFromJson(String json) {
        itemList.clear();
        if (json == null || json.isBlank()) {
            ratesTable.setItems(itemList);
            return;
        }
        JSONArray array = new JSONArray(json);
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            String type = obj.getString("rate_type");
            String name = obj.getString("name");
            double cost = obj.getDouble("cost");
            String currency = obj.getString("currency");
            String details = parseDetails(type, obj);

            RateItem item = new RateItem(type, name, cost, currency, details);
            item.selectedProperty().addListener((o, oldV, newV) -> updateTotal());
            itemList.add(item);
        }
        ratesTable.setItems(itemList);
    }

    private String parseDetails(String rateType, JSONObject obj) {
        return switch (rateType) {
            case "consumption" -> String.format("Unit: %s, Price/Unit: %.2f",
                    obj.optString("unit", "N/A"),
                    obj.optDouble("unit_price", 0.0));

            case "tiered" -> String.format("Unit: %s, Price/Unit: %.2f, Range: %d-%d",
                    obj.optString("unit", "N/A"),
                    obj.optDouble("unit_price", 0.0),
                    obj.optInt("min_units", 0),
                    obj.optInt("max_units", Integer.MAX_VALUE));

            case "subscription" -> "Period: " + obj.optString("billing_period", "N/A");

            case "one_time" -> obj.has("valid_until")
                    ? "Valid until: " + obj.getString("valid_until")
                    : "";

            case "fixed" -> "Fixed cost";

            default -> "Unknown rate type";
        };
    }

    private void updateTotal() {
        double sum = itemList.stream()
                .filter(RateItem::isSelected)
                .mapToDouble(RateItem::getCost)
                .sum();
        lblTotal.setText(String.format("%.2f", sum));
    }

    /**
     * Instead of showing an Alert with the summary, we open the FXML "payment-summary.fxml"
     * and pass all data to its controller to show the breakdown and confirmation there.
     */
    private void onPayClicked() {
        List<RateItem> selectedItems = itemList.stream()
                .filter(RateItem::isSelected)
                .collect(Collectors.toList());
        if (selectedItems.isEmpty()) {
            AlertHelper.showStyledAlert(
                    javafx.scene.control.Alert.AlertType.WARNING,
                    "Validation",
                    null,
                    "Please select at least one rate."
            );
            return;
        }

        List<PaymentRequestDto.RateItemDto> selectedDtos = selectedItems.stream()
                .map(item -> new PaymentRequestDto.RateItemDto(
                        item.getName(),
                        item.getCost(),
                        item.getCurrency()
                ))
                .collect(Collectors.toList());

        try {
            String fxmlPath = "/fxml/payment-summary.fxml";
            java.net.URL fxmlUrl = getClass().getResource(fxmlPath);

            if (fxmlUrl == null) {
                throw new IOException("FXML file does not exist in classpath: " + fxmlPath);
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            PaymentSummaryController summaryCtrl = loader.getController();

            summaryCtrl.initSummary(
                    serviceDto,
                    selectedDtos,
                    providerAccount,
                    () -> {
                        org.jala.university.application.dto.AccountDto updated =
                                accountFacade.findById(userAccount.getId());
                        ClientMenuController.instance.updateAccount(updated);
                        ClientMenuController.instance.onHome();
                    }
            );

            Stage dialog = new Stage();
            dialog.initOwner(ratesTable.getScene().getWindow());
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Payment Summary - Service " + serviceDto.getId());
            dialog.setScene(new Scene(root));
            dialog.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            AlertHelper.showStyledAlert(
                    javafx.scene.control.Alert.AlertType.ERROR,
                    "Error",
                    null,
                    "Could not open the payment summary window."
            );
        }
    }

    private UUID bytesToUUID(byte[] bytes) {
        ByteBuffer bb = ByteBuffer.wrap(bytes);
        return new UUID(bb.getLong(), bb.getLong());
    }

    /**
     * Inner class representing each rate row in the table.
     */
    public static final class RateItem {
        private final SimpleStringProperty type;
        private final SimpleStringProperty name;
        private final SimpleDoubleProperty cost;
        private final SimpleStringProperty currency;
        private final SimpleStringProperty details;
        private final SimpleBooleanProperty selected;

        public RateItem(String type,
                        String name,
                        double cost,
                        String currency,
                        String details) {
            this.type = new SimpleStringProperty(type);
            this.name = new SimpleStringProperty(name);
            this.cost = new SimpleDoubleProperty(cost);
            this.currency = new SimpleStringProperty(currency);
            this.details = new SimpleStringProperty(details);
            this.selected = new SimpleBooleanProperty(false);
        }

        public SimpleStringProperty typeProperty() {
            return type;
        }

        public SimpleStringProperty nameProperty() {
            return name;
        }

        public SimpleDoubleProperty costProperty() {
            return cost;
        }

        public SimpleStringProperty currencyProperty() {
            return currency;
        }

        public SimpleStringProperty detailsProperty() {
            return details;
        }

        public SimpleBooleanProperty selectedProperty() {
            return selected;
        }

        public String getName() {
            return name.get();
        }

        public double getCost() {
            return cost.get();
        }

        public String getCurrency() {
            return currency.get();
        }

        public String getDetails() {
            return details.get();
        }

        public boolean isSelected() {
            return selected.get();
        }
    }
}
