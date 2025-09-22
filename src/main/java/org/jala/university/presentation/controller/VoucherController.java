package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.jala.university.application.dto.AccountDto;
import org.jala.university.application.dto.PaymentRequestDto;
import org.jala.university.application.dto.PaymentResultDto;
import org.jala.university.application.dto.ServiceDto;
import org.jala.university.presentation.util.AlertHelper;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class VoucherController {

    private static final PDRectangle RECEIPT_SIZE = new PDRectangle(600, 900);
    private static final float TOP_MARGIN = 70f;
    private static final float SIDE_MARGIN = 40f;
    private static final float FONT_SIZE = 11f;
    private static final float HEADER_IMAGE_HEIGHT = 120f;

    private static final String BACKGROUND_COLOR = "#FFF1D5";
    private static final String TEXT_COLOR = "#222222";
    private static final String TABLE_BORDER_COLOR = "#5CB338";
    private static final String FOOTER_COLOR = "#666666";
    private static final String SUCCESS_COLOR = "#5CB338";
    private static final String ERROR_COLOR = "#E53E3E";

    private static final float SMALL_SPACING = 8f;
    private static final float MEDIUM_SPACING = 16f;
    private static final float LARGE_SPACING = 24f;
    private static final float SECTION_SPACING = 12f;

    private static final float TABLE_WIDTH = 500f;
    private static final float TABLE_START_X = (RECEIPT_SIZE.getWidth() - TABLE_WIDTH) / 2;
    private static final float TABLE_COL1_WIDTH = 280f;
    private static final float TABLE_COL2_WIDTH = 110f;
    private static final float TABLE_COL3_WIDTH = 80f;
    private static final float TABLE_ROW_HEIGHT = 22f;
    private static final float TABLE_HEADER_HEIGHT = 30f;
    private static final float TABLE_CELL_PADDING = 10f;
    private static final float TABLE_BORDER_WIDTH = 1.5f;

    private static final float SECTION_TITLE_FONT_EXTRA = 2f;
    private static final float STATUS_FONT_EXTRA = 4f;
    private static final float TABLE_HEADER_FONT_EXTRA = 1f;

    private static final int HEX_COLOR_LENGTH = 7;
    private static final int RED_START_INDEX = 1;
    private static final int RED_END_INDEX = 3;
    private static final int GREEN_START_INDEX = 3;
    private static final int GREEN_END_INDEX = 5;
    private static final int BLUE_START_INDEX = 5;
    private static final int BLUE_END_INDEX = 7;
    private static final int HEX_BASE = 16;

    private static final float FOOTER_HEIGHT = 40f;
    private static final String FOOTER_TEXT = "© 2025 JalaBank. All rights reserved.";
    private static final float FOOTER_FONT_REDUCTION = 1f;

    private static final float PDFBOX_FONT_SCALE_FACTOR = 1000f;

    private static final float LABEL_COLUMN_WIDTH = 120f;
    private static final float TABLE_HEADER_VERTICAL_OFFSET = 20f;
    private static final float TABLE_ROW_VERTICAL_OFFSET = 5f;
    private static final float TABLE_COLUMN_CENTER_ADJUST = 20f;

    @FXML
    private Button btnDownload;
    @FXML
    private Button btnAccept;

    private PaymentResultDto result;
    private ServiceDto serviceDto;
    private AccountDto userAccount;
    private List<PaymentRequestDto.RateItemDto> items;
    private double totalToPay;

    public void setVoucherData(PaymentResultDto result,
                               ServiceDto serviceDto,
                               AccountDto userAccount,
                               List<PaymentRequestDto.RateItemDto> items,
                               double totalToPay) {
        this.result = result;
        this.serviceDto = serviceDto;
        this.userAccount = userAccount;
        this.items = items;
        this.totalToPay = totalToPay;
    }

    @FXML
    public void initialize() {
        btnDownload.setOnAction(evt -> downloadVoucher());
        btnAccept.setOnAction(evt -> closeDialog());
    }

    private void downloadVoucher() {
        if (result == null) {
            showErrorAlert("No data available.");
            return;
        }
        File file = getSaveLocation();
        if (file == null) {
            return;
        }
        generatePDF(file);
    }

    private File getSaveLocation() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Voucher");
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"));
        chooser.setInitialFileName("JalaBank_Payment_Voucher_" + timestamp + ".pdf");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        return chooser.showSaveDialog(btnDownload.getScene().getWindow());
    }

    private void generatePDF(File file) {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(RECEIPT_SIZE);
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {

                setNonStrokingColor(cs, BACKGROUND_COLOR);
                cs.addRect(0, 0, RECEIPT_SIZE.getWidth(), RECEIPT_SIZE.getHeight());
                cs.fill();

                setNonStrokingColor(cs, TEXT_COLOR);

                float y = RECEIPT_SIZE.getHeight() - TOP_MARGIN;

                drawHeaderImage(cs, doc, y);
                y -= HEADER_IMAGE_HEIGHT + LARGE_SPACING;

                y = drawSectionTitle(cs, y, "TRANSACTION DETAILS");
                y = writeLine(cs, y,
                        "Date:", LocalDateTime.now().format(DateTimeFormatter.ISO_DATE));
                y = writeLine(cs, y,
                        "Time:", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                y = writeLine(cs, y,
                        "Transaction ID:", "#" + System.currentTimeMillis());
                y -= SECTION_SPACING;

                y = drawSectionTitle(cs, y, "SERVICE INFORMATION");
                y = writeLine(cs, y, "Provider:", serviceDto.getProviderName());
                y = writeLine(cs, y, "Service:", serviceDto.getServiceTypeName());
                y -= SECTION_SPACING;

                y = drawSectionTitle(cs, y, "CLIENT INFORMATION");
                y = writeLine(cs, y, "Client:", userAccount.getName());
                y = writeLine(cs, y, "Account:", userAccount.getAccountNumber());
                y -= SECTION_SPACING;

                y = drawSectionTitle(cs, y, "PAYMENT DETAILS");
                y = drawPaymentTable(cs, y);
                y -= LARGE_SPACING;

                y = drawStatus(cs, y);

                drawFooter(cs);
            }
            doc.save(file);
            showSuccessAlert("Voucher saved successfully.");
        } catch (IOException e) {
            showErrorAlert("Error generating voucher: " + e.getMessage());
        }
    }

    private void drawHeaderImage(PDPageContentStream cs, PDDocument doc, float y) throws IOException {
        try (InputStream is = getClass().getResourceAsStream("/images/Header_Payment_Voucher.png")) {
            if (is != null) {
                PDImageXObject image = PDImageXObject.createFromByteArray(doc, is.readAllBytes(), "header");
                float width = RECEIPT_SIZE.getWidth() - 2 * SIDE_MARGIN;
                float scale = width / image.getWidth();
                float scaledHeight = image.getHeight() * scale;

                cs.drawImage(image, SIDE_MARGIN, y - scaledHeight, width, scaledHeight);
            }
        }
    }

    private float drawSectionTitle(PDPageContentStream cs, float y, String title) throws IOException {
        cs.setFont(PDType1Font.HELVETICA_BOLD, FONT_SIZE + SECTION_TITLE_FONT_EXTRA);
        writeText(cs, title, SIDE_MARGIN, y);
        return y - MEDIUM_SPACING;
    }

    private float writeLine(PDPageContentStream cs, float y, String label, String value) throws IOException {
        cs.setFont(PDType1Font.HELVETICA_BOLD, FONT_SIZE);
        writeText(cs, label, SIDE_MARGIN, y);

        cs.setFont(PDType1Font.HELVETICA, FONT_SIZE);
        writeText(cs, value, SIDE_MARGIN + LABEL_COLUMN_WIDTH, y);

        return y - MEDIUM_SPACING;
    }

    private float drawPaymentTable(PDPageContentStream cs, float y) throws IOException {
        float tableTop = y;
        float tableBottom = y - TABLE_HEADER_HEIGHT - (items.size() * TABLE_ROW_HEIGHT) - TABLE_ROW_HEIGHT;

        setStrokingColor(cs, TABLE_BORDER_COLOR);
        cs.setLineWidth(TABLE_BORDER_WIDTH);
        cs.addRect(TABLE_START_X, tableBottom, TABLE_WIDTH, y - tableBottom);
        cs.stroke();

        float col1 = TABLE_START_X;
        float col2 = col1 + TABLE_COL1_WIDTH;
        float col3 = col2 + TABLE_COL2_WIDTH;

        cs.moveTo(col2, tableBottom);
        cs.lineTo(col2, y);
        cs.stroke();

        cs.moveTo(col3, tableBottom);
        cs.lineTo(col3, y);
        cs.stroke();

        setNonStrokingColor(cs, TABLE_BORDER_COLOR);
        cs.setFont(PDType1Font.HELVETICA_BOLD,
                FONT_SIZE + TABLE_HEADER_FONT_EXTRA);
        writeText(cs, "CONCEPT",
                col1 + TABLE_CELL_PADDING, y - TABLE_HEADER_VERTICAL_OFFSET);
        writeText(cs, "AMOUNT",
                col2 + (TABLE_COL2_WIDTH / 2) - TABLE_COLUMN_CENTER_ADJUST, y - TABLE_HEADER_VERTICAL_OFFSET);
        writeText(cs, "CURRENCY",
                col3 + (TABLE_COL3_WIDTH / 2) - TABLE_COLUMN_CENTER_ADJUST, y - TABLE_HEADER_VERTICAL_OFFSET);

        float headerLineY = y - TABLE_HEADER_HEIGHT;
        cs.moveTo(TABLE_START_X, headerLineY);
        cs.lineTo(TABLE_START_X + TABLE_WIDTH, headerLineY);
        cs.stroke();
        y = headerLineY;

        setNonStrokingColor(cs, TEXT_COLOR);
        cs.setFont(PDType1Font.HELVETICA, FONT_SIZE);
        for (PaymentRequestDto.RateItemDto item : items) {

            y -= TABLE_ROW_HEIGHT;
            cs.moveTo(TABLE_START_X, y);
            cs.lineTo(TABLE_START_X + TABLE_WIDTH, y);
            cs.stroke();

            writeText(cs, item.name(),
                    col1 + TABLE_CELL_PADDING, y + TABLE_ROW_VERTICAL_OFFSET);
            writeText(cs, String.format("%.2f", item.cost()),
                    col2 + (TABLE_COL2_WIDTH / 2) - TABLE_COLUMN_CENTER_ADJUST, y + TABLE_ROW_VERTICAL_OFFSET);
            writeText(cs, item.currency(),
                    col3 + (TABLE_COL3_WIDTH / 2) - TABLE_COLUMN_CENTER_ADJUST, y + TABLE_ROW_VERTICAL_OFFSET);
        }

        y -= TABLE_ROW_HEIGHT;
        cs.moveTo(TABLE_START_X, y);
        cs.lineTo(TABLE_START_X + TABLE_WIDTH, y);
        cs.stroke();

        setNonStrokingColor(cs, TEXT_COLOR);
        cs.setFont(PDType1Font.HELVETICA_BOLD,
                FONT_SIZE + 1);
        writeText(cs, "TOTAL TO PAY:",
                col1 + TABLE_CELL_PADDING, y + TABLE_ROW_VERTICAL_OFFSET);
        writeText(cs, String.format("%.2f", totalToPay),
                col2 + (TABLE_COL2_WIDTH / 2) - TABLE_COLUMN_CENTER_ADJUST, y + TABLE_ROW_VERTICAL_OFFSET);
        writeText(cs, items.get(0).currency(),
                col3 + (TABLE_COL3_WIDTH / 2) - TABLE_COLUMN_CENTER_ADJUST, y + TABLE_ROW_VERTICAL_OFFSET);

        return tableBottom - MEDIUM_SPACING;
    }

    private float drawStatus(PDPageContentStream cs, float y) throws IOException {
        String statusText = result.success() ? "PAYMENT SUCCESSFUL" : "PAYMENT REJECTED";
        String message = result.message();
        String statusColor = result.success() ? SUCCESS_COLOR : ERROR_COLOR;

        setNonStrokingColor(cs, statusColor);
        cs.setFont(PDType1Font.HELVETICA_BOLD, FONT_SIZE + STATUS_FONT_EXTRA);
        writeText(cs, statusText, SIDE_MARGIN, y);

        setNonStrokingColor(cs, TEXT_COLOR);
        cs.setFont(PDType1Font.HELVETICA, FONT_SIZE);
        writeText(cs, message, SIDE_MARGIN, y - MEDIUM_SPACING);

        return y - LARGE_SPACING;
    }

    private void drawFooter(PDPageContentStream cs) throws IOException {
        setNonStrokingColor(cs, FOOTER_COLOR);
        cs.setFont(PDType1Font.HELVETICA, FONT_SIZE - FOOTER_FONT_REDUCTION);
        writeCenteredText(cs, FOOTER_TEXT, FOOTER_HEIGHT);
    }

    private void setNonStrokingColor(PDPageContentStream cs, String hexColor) throws IOException {
        if (hexColor.startsWith("#") && hexColor.length() == HEX_COLOR_LENGTH) {
            int r = Integer.parseInt(hexColor.substring(RED_START_INDEX, RED_END_INDEX), HEX_BASE);
            int g = Integer.parseInt(hexColor.substring(GREEN_START_INDEX, GREEN_END_INDEX), HEX_BASE);
            int b = Integer.parseInt(hexColor.substring(BLUE_START_INDEX, BLUE_END_INDEX), HEX_BASE);
            cs.setNonStrokingColor(r, g, b);
        }
    }

    private void setStrokingColor(PDPageContentStream cs, String hexColor) throws IOException {
        if (hexColor.startsWith("#") && hexColor.length() == HEX_COLOR_LENGTH) {
            int r = Integer.parseInt(hexColor.substring(RED_START_INDEX, RED_END_INDEX), HEX_BASE);
            int g = Integer.parseInt(hexColor.substring(GREEN_START_INDEX, GREEN_END_INDEX), HEX_BASE);
            int b = Integer.parseInt(hexColor.substring(BLUE_START_INDEX, BLUE_END_INDEX), HEX_BASE);
            cs.setStrokingColor(r, g, b);
        }
    }

    private void writeText(PDPageContentStream cs, String text, float x, float y) throws IOException {
        cs.beginText();
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }

    private void writeCenteredText(PDPageContentStream cs, String text, float y) throws IOException {
        float textWidth = PDType1Font.HELVETICA.getStringWidth(text) / PDFBOX_FONT_SCALE_FACTOR * FONT_SIZE;
        float x = (RECEIPT_SIZE.getWidth() - textWidth) / 2;
        writeText(cs, text, x, y);
    }

    private void showSuccessAlert(String message) {
        AlertHelper.showStyledAlert(Alert.AlertType.INFORMATION, "Success", null, message);
    }

    private void showErrorAlert(String message) {
        AlertHelper.showStyledAlert(Alert.AlertType.ERROR, "Error", null, message);
    }

    private void closeDialog() {
        Stage stage = (Stage) btnAccept.getScene().getWindow();
        stage.close();
    }
}
