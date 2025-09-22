package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.PaymentHistoryDto;
import org.jala.university.application.dto.ProviderDto;
import org.jala.university.application.dto.ServiceDto;
import org.jala.university.application.service.PaymentHistoryService;
import org.jala.university.application.service.PaymentHistoryServiceImpl;
import org.jala.university.application.service.ProviderService;
import org.jala.university.application.service.ServiceService;
import org.jala.university.presentation.util.AlertHelper;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public final class PaymentHistoryController {
    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentHistoryController.class);

    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> filterComboBox;
    @FXML
    private DatePicker startDatePicker;
    @FXML
    private DatePicker endDatePicker;
    @FXML
    private TableView<PaymentHistoryRow> paymentsTable;
    @FXML
    private TableColumn<PaymentHistoryRow, String> paymentDateColumn;
    @FXML
    private TableColumn<PaymentHistoryRow, String> providerColumn;
    @FXML
    private TableColumn<PaymentHistoryRow, String> serviceColumn;
    @FXML
    private TableColumn<PaymentHistoryRow, Double> amountColumn;
    @FXML
    private TableColumn<PaymentHistoryRow, String> currencyColumn;
    @FXML
    private TableColumn<PaymentHistoryRow, String> statusColumn;
    @FXML
    private TableColumn<PaymentHistoryRow, Void> actionsColumn;

    private final ObservableList<PaymentHistoryRow> masterData = FXCollections.observableArrayList();
    private FilteredList<PaymentHistoryRow> filteredData;
    private final PaymentHistoryService historyService = new PaymentHistoryServiceImpl();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final int DATE_SUBSTRING_LENGTH = 10;
    private final ProviderService providerService = ServiceFactoryExternalPayment.providerService();
    private final ServiceService serviceService = ServiceFactoryExternalPayment.serviceService();
    private static final double DIALOG_PREF_WIDTH = 500;

    @FXML
    public void initialize() {
        paymentDateColumn.setCellValueFactory(new PropertyValueFactory<>("paymentDateFormatted"));
        providerColumn.setCellValueFactory(new PropertyValueFactory<>("providerName"));
        serviceColumn.setCellValueFactory(new PropertyValueFactory<>("serviceName"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        currencyColumn.setCellValueFactory(new PropertyValueFactory<>("currency"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        addButtonToActionsColumn();
        loadPaymentHistory();
        filteredData = new FilteredList<>(masterData, row -> true);
        paymentsTable.setItems(filteredData);
        setupSearchFieldListener();
        setupFilterComboBoxListener();
        setupDatePickersListener();
    }

    private void loadPaymentHistory() {
        List<PaymentHistoryDto> dtos = historyService.getAll();
        List<PaymentHistoryRow> rows = dtos.stream()
                .map(dto -> new PaymentHistoryRow(
                        dto.getId(),
                        dto.getPaymentDate().format(dateFormatter),
                        getProviderNameById(dto.getProviderId()),
                        getServiceNameById(dto.getServiceId()),
                        dto.getAmount(),
                        dto.getCurrency(),
                        dto.getStatus()
                ))
                .toList();
        masterData.setAll(rows);
        filterComboBox.getItems().addAll(
                masterData.stream()
                        .map(PaymentHistoryRow::getStatus)
                        .distinct()
                        .sorted()
                        .toList()
        );
    }

    private void addButtonToActionsColumn() {
        actionsColumn.setCellFactory(col -> new TableCell<>() {
            private final Button detailBtn = new Button("View Details");

            {
                detailBtn.getStyleClass().add("small-button");
                detailBtn.setOnAction(evt -> {
                    PaymentHistoryRow rowData = getTableView().getItems().get(getIndex());
                    onViewDetails(rowData.getId());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : detailBtn);
            }
        });
    }

    private void setupSearchFieldListener() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
    }

    private void setupFilterComboBoxListener() {
        filterComboBox.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());
    }

    private void setupDatePickersListener() {
        startDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        endDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());
    }

    private void applyFilters() {
        String searchText = searchField.getText() != null
                ? searchField.getText().toLowerCase()
                : "";
        String selectedFilter = filterComboBox.getValue();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        filteredData.setPredicate(row -> {
            boolean matchesSearch = searchText.isEmpty()
                    || row.getProviderName().toLowerCase().contains(searchText)
                    || row.getServiceName().toLowerCase().contains(searchText)
                    || row.getStatus().toLowerCase().contains(searchText)
                    || row.getPaymentDateFormatted().toLowerCase().contains(searchText);

            boolean matchesState = selectedFilter == null
                    || selectedFilter.isEmpty()
                    || row.getStatus().equals(selectedFilter);

            boolean matchesDateRange = true;
            if (startDate != null || endDate != null) {
                LocalDate rowDate = LocalDate.parse(
                        row.getPaymentDateFormatted().substring(0, DATE_SUBSTRING_LENGTH),
                        DateTimeFormatter.ofPattern("dd/MM/yyyy")
                );
                if (startDate != null && rowDate.isBefore(startDate)) {
                    matchesDateRange = false;
                }
                if (endDate != null && rowDate.isAfter(endDate)) {
                    matchesDateRange = false;
                }
            }
            return matchesSearch && matchesState && matchesDateRange;
        });
    }

    private void onViewDetails(UUID paymentId) {
        PaymentHistoryDto dto = historyService.getById(paymentId);
        if (dto == null) {
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    "Payment Record Not Found",
                    "The requested payment record could not be found."
            );
            return;
        }

        String dateTime = dto.getPaymentDate().format(dateFormatter);
        String date = dateTime.substring(0, DATE_SUBSTRING_LENGTH);
        String time = dateTime.substring(DATE_SUBSTRING_LENGTH + 1);

        String providerName = getProviderNameById(dto.getProviderId());
        String serviceName = getServiceNameById(dto.getServiceId());

        StringBuilder detailsSB = new StringBuilder();
        try {
            JSONArray array = new JSONArray(dto.getPaymentDetails());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String item = obj.optString("name", "—");
                double cost = obj.optDouble("cost", 0.0);
                String currency = obj.optString("currency", "");
                detailsSB.append(String.format("• %s: %.2f %s\n", item, cost, currency));
            }
        } catch (Exception e) {
            detailsSB.append("No details available.");
        }

        String content = String.format(
                "Date: %s\nTime: %s\nProvider: %s\nService: %s\n\nDetails:\n%s\nTotal: %.2f\nCurrency: %s",
                date, time, providerName, serviceName, detailsSB, dto.getAmount(), dto.getCurrency()
        );

        AlertHelper.showStyledAlert(
                Alert.AlertType.INFORMATION,
                "Payment Details",
                "Reference: " + dto.getPaymentReference(),
                content
        );
    }

    @FXML
    private void onShowSummary() {
        double total = filteredData.stream()
                .mapToDouble(PaymentHistoryRow::getAmount)
                .sum();
        long count = filteredData.size();

        AlertHelper.showStyledAlert(
                Alert.AlertType.INFORMATION,
                "Filtered Payments Summary",
                "Records: " + count,
                String.format("Total amount: %.2f", total)
        );
    }

    @FXML
    private void onExportReport() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/export-report.fxml"));
            Parent pane = loader.load();
            ExportReportController ctrl = loader.getController();
            ctrl.setRows(filteredData.stream().toList());
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Export Report");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(pane));
            dialogStage.showAndWait();
        } catch (IOException e) {
            LOGGER.error("Error opening export window.", e);
            AlertHelper.showStyledAlert(
                    Alert.AlertType.ERROR,
                    "Export Error",
                    "Error Opening Export Window",
                    "An error occurred while trying to open the export window."
            );
        }
    }

    private String getProviderNameById(Integer providerId) {
        if (providerId == null) {
            return "";
        }
        List<ProviderDto> providers = providerService.getProviders();
        return providers.stream()
                .filter(dto -> dto.getId().equals(providerId))
                .map(ProviderDto::getName)
                .findFirst()
                .orElse("—");
    }

    private String getServiceNameById(Integer serviceId) {
        if (serviceId == null) {
            return "";
        }
        List<ServiceDto> services = serviceService.getAllServices();
        return services.stream()
                .filter(dto -> dto.getId().equals(serviceId))
                .map(ServiceDto::getServiceTypeName)
                .findFirst()
                .orElse("—");
    }

    public static final class PaymentHistoryRow {
        private final UUID id;
        private final String paymentDateFormatted;
        private final String providerName;
        private final String serviceName;
        private final Double amount;
        private final String currency;
        private final String status;

        public PaymentHistoryRow(
                UUID id,
                String paymentDateFormatted,
                String providerName,
                String serviceName,
                Double amount,
                String currency,
                String status
        ) {
            this.id = id;
            this.paymentDateFormatted = paymentDateFormatted;
            this.providerName = providerName;
            this.serviceName = serviceName;
            this.amount = amount;
            this.currency = currency;
            this.status = status;
        }

        public UUID getId() {
            return id;
        }

        public String getPaymentDateFormatted() {
            return paymentDateFormatted;
        }

        public String getProviderName() {
            return providerName;
        }

        public String getServiceName() {
            return serviceName;
        }

        public Double getAmount() {
            return amount;
        }

        public String getCurrency() {
            return currency;
        }

        public String getStatus() {
            return status;
        }
    }
}
