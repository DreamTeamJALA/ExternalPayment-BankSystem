package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class ExportReportController {
    private static final PDRectangle PAGE_SIZE = PDRectangle.LETTER;
    private static final String BACKGROUND_COLOR = "#FFF1D5";
    private static final String TEXT_COLOR = "#222222";
    private static final String TABLE_BORDER_COLOR = "#5CB338";
    private static final String FOOTER_COLOR = "#666666";
    private static final String SUCCESS_COLOR = "#5CB338";
    private static final String ERROR_COLOR = "#E53E3E";

    private static final float TOP_MARGIN = 70f;
    private static final float SIDE_MARGIN = 40f;
    private static final float FONT_SIZE = 11f;
    private static final float HEADER_IMAGE_HEIGHT = 120f;
    private static final float HEADER_IMAGE_SPACING = 15f;
    private static final float BOTTOM_MARGIN = 50f;
    private static final float TABLE_ROW_HEIGHT = 22f;
    private static final float TABLE_HEADER_HEIGHT = 30f;
    private static final float TABLE_BORDER_WIDTH = 1.5f;
    private static final float TITLE_FONT_SIZE = 14f;
    private static final float TABLE_ROW_BORDER_WIDTH = 0.5f;
    private static final int PDF_TEXT_SCALE_FACTOR = 1000;
    private static final float FOOTER_FONT_SIZE = FONT_SIZE - 1;

    private static final float DATE_COL_WIDTH = 90f;
    private static final float PROVIDER_COL_WIDTH = 100f;
    private static final float SERVICE_COL_WIDTH = 100f;
    private static final float AMOUNT_COL_WIDTH = 70f;
    private static final float CURRENCY_COL_WIDTH = 70f;
    private static final float STATUS_COL_WIDTH = 70f;

    private static final float TABLE_WIDTH = DATE_COL_WIDTH + PROVIDER_COL_WIDTH + SERVICE_COL_WIDTH
            + AMOUNT_COL_WIDTH + CURRENCY_COL_WIDTH + STATUS_COL_WIDTH;
    private static final float TABLE_START_X = SIDE_MARGIN;

    private static final float SMALL_SPACING = 8f;
    private static final float MEDIUM_SPACING = 16f;
    private static final float LARGE_SPACING = 24f;

    private static final int HEX_COLOR_LENGTH = 7;
    private static final int RED_START_INDEX = 1;
    private static final int RED_END_INDEX = 3;
    private static final int GREEN_START_INDEX = 3;
    private static final int GREEN_END_INDEX = 5;
    private static final int BLUE_START_INDEX = 5;
    private static final int BLUE_END_INDEX = 7;
    private static final int HEX_BASE = 16;

    @FXML
    private Button exportPdfButton;
    @FXML
    private Button exportCsvButton;

    private List<PaymentHistoryController.PaymentHistoryRow> rows;

    public void setRows(List<PaymentHistoryController.PaymentHistoryRow> rows) {
        this.rows = rows;
    }

    private String generateFileName(String extension) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmm");
        return "JalaBank_Payment_History_Report_" + now.format(formatter) + extension;
    }

    @FXML
    private void onExportPDF() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save PDF");
        chooser.setInitialFileName(generateFileName(".pdf"));
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File file = chooser.showSaveDialog(exportPdfButton.getScene().getWindow());

        if (file != null) {
            try (PDDocument doc = new PDDocument()) {
                PDPage page = new PDPage(PAGE_SIZE);
                doc.addPage(page);

                PDPageContentStream cs = new PDPageContentStream(doc, page);
                float pageHeight = page.getMediaBox().getHeight();
                float pageWidth = page.getMediaBox().getWidth();
                float yPosition = pageHeight - TOP_MARGIN;

                setNonStrokingColor(cs, BACKGROUND_COLOR);
                cs.addRect(0, 0, pageWidth, pageHeight);
                cs.fill();
                setNonStrokingColor(cs, TEXT_COLOR);

                drawHeaderImage(doc, cs, pageWidth, yPosition);
                yPosition -= HEADER_IMAGE_HEIGHT + LARGE_SPACING;

                cs.setFont(PDType1Font.HELVETICA_BOLD, TITLE_FONT_SIZE);
                writeText(cs, "PAYMENT HISTORY REPORT", SIDE_MARGIN, yPosition);
                yPosition -= LARGE_SPACING;

                yPosition = drawTableHeader(cs, yPosition);
                yPosition -= TABLE_HEADER_HEIGHT;

                for (int i = 0; i < rows.size(); i++) {
                    var r = rows.get(i);

                    if (yPosition < BOTTOM_MARGIN) {
                        cs.close();
                        page = new PDPage(PAGE_SIZE);
                        doc.addPage(page);
                        cs = new PDPageContentStream(doc, page);

                        setNonStrokingColor(cs, BACKGROUND_COLOR);
                        cs.addRect(0, 0, pageWidth, pageHeight);
                        cs.fill();
                        setNonStrokingColor(cs, TEXT_COLOR);

                        yPosition = pageHeight - TOP_MARGIN;
                        cs.setFont(PDType1Font.HELVETICA_BOLD, TITLE_FONT_SIZE);
                        writeText(cs, "PAYMENT HISTORY REPORT (continued)", SIDE_MARGIN, yPosition);
                        yPosition -= LARGE_SPACING;
                        yPosition = drawTableHeader(cs, yPosition);
                        yPosition -= TABLE_HEADER_HEIGHT;
                    }

                    drawTableRow(cs, r, yPosition);
                    yPosition -= TABLE_ROW_HEIGHT;
                }

                drawFooter(cs, pageHeight);

                cs.close();
                doc.save(file);
                showAlert("PDF exported successfully.");
                closeWindow();
            } catch (IOException e) {
                showAlert("Error exporting PDF: " + e.getMessage());
            }
        }
    }

    private void drawHeaderImage(PDDocument doc, PDPageContentStream cs,
                                 float pageWidth, float yStart) throws IOException {
        try (InputStream is = getClass().getResourceAsStream("/images/Header_Payment_History_Report.png")) {
            if (is != null) {
                PDImageXObject image = PDImageXObject.createFromByteArray(doc, is.readAllBytes(), "header");
                float maxImageWidth = pageWidth - 2 * SIDE_MARGIN;
                float scale = maxImageWidth / image.getWidth();
                float scaledHeight = image.getHeight() * scale;
                if (scaledHeight > HEADER_IMAGE_HEIGHT) {
                    scale = HEADER_IMAGE_HEIGHT / image.getHeight();
                    scaledHeight = HEADER_IMAGE_HEIGHT;
                }
                float imageWidth = image.getWidth() * scale;
                float imageX = SIDE_MARGIN + (maxImageWidth - imageWidth) / 2;
                cs.drawImage(image, imageX, yStart - scaledHeight, imageWidth, scaledHeight);
            }
        } catch (IOException e) {
            System.err.println("Error loading header image: " + e.getMessage());
        }
    }

    private float drawTableHeader(PDPageContentStream cs, float y) throws IOException {
        if (TABLE_WIDTH > (PAGE_SIZE.getWidth() - 2 * SIDE_MARGIN)) {
            throw new IOException("Table width exceeds page margins");
        }

        float tableTop = y;
        float tableBottom = y - TABLE_HEADER_HEIGHT;

        setNonStrokingColor(cs, TABLE_BORDER_COLOR);
        cs.addRect(TABLE_START_X, tableBottom, TABLE_WIDTH, TABLE_HEADER_HEIGHT);
        cs.fill();

        setStrokingColor(cs, TABLE_BORDER_COLOR);
        cs.setLineWidth(TABLE_BORDER_WIDTH);
        cs.addRect(TABLE_START_X, tableBottom, TABLE_WIDTH, TABLE_HEADER_HEIGHT);
        cs.stroke();

        float x = TABLE_START_X;
        drawVerticalLine(cs, x, tableBottom, TABLE_HEADER_HEIGHT);

        x += DATE_COL_WIDTH;
        drawVerticalLine(cs, x, tableBottom, TABLE_HEADER_HEIGHT);

        x += PROVIDER_COL_WIDTH;
        drawVerticalLine(cs, x, tableBottom, TABLE_HEADER_HEIGHT);

        x += SERVICE_COL_WIDTH;
        drawVerticalLine(cs, x, tableBottom, TABLE_HEADER_HEIGHT);

        x += AMOUNT_COL_WIDTH;
        drawVerticalLine(cs, x, tableBottom, TABLE_HEADER_HEIGHT);

        x += CURRENCY_COL_WIDTH;
        drawVerticalLine(cs, x, tableBottom, TABLE_HEADER_HEIGHT);

        drawVerticalLine(cs, TABLE_START_X + TABLE_WIDTH, tableBottom, TABLE_HEADER_HEIGHT);

        setNonStrokingColor(cs, Color.WHITE);
        cs.setFont(PDType1Font.HELVETICA_BOLD, FONT_SIZE);

        float textY = tableBottom + (TABLE_HEADER_HEIGHT / 2) - (FONT_SIZE / 2);
        writeTextCenteredInCell(cs, "Date", TABLE_START_X, DATE_COL_WIDTH, textY);

        float providerColX = TABLE_START_X + DATE_COL_WIDTH;
        writeTextCenteredInCell(cs, "Provider", providerColX, PROVIDER_COL_WIDTH, textY);

        float serviceColX = providerColX + PROVIDER_COL_WIDTH;
        writeTextCenteredInCell(cs, "Service", serviceColX, SERVICE_COL_WIDTH, textY);

        float amountColX = serviceColX + SERVICE_COL_WIDTH;
        writeTextCenteredInCell(cs, "Amount", amountColX, AMOUNT_COL_WIDTH, textY);

        float currencyColX = amountColX + AMOUNT_COL_WIDTH;
        writeTextCenteredInCell(cs, "Currency", currencyColX, CURRENCY_COL_WIDTH, textY);

        float statusColX = currencyColX + CURRENCY_COL_WIDTH;
        writeTextCenteredInCell(cs, "Status", statusColX, STATUS_COL_WIDTH, textY);

        setNonStrokingColor(cs, TEXT_COLOR);
        return tableBottom;
    }

    private void drawTableRow(PDPageContentStream cs,
                              PaymentHistoryController.PaymentHistoryRow r, float y) throws IOException {
        float rowBottom = y - TABLE_ROW_HEIGHT;

        setStrokingColor(cs, TABLE_BORDER_COLOR);
        cs.setLineWidth(TABLE_ROW_BORDER_WIDTH);
        cs.addRect(TABLE_START_X, rowBottom, TABLE_WIDTH, TABLE_ROW_HEIGHT);
        cs.stroke();

        float x = TABLE_START_X;
        drawVerticalLine(cs, x, rowBottom, TABLE_ROW_HEIGHT);

        x += DATE_COL_WIDTH;
        drawVerticalLine(cs, x, rowBottom, TABLE_ROW_HEIGHT);

        x += PROVIDER_COL_WIDTH;
        drawVerticalLine(cs, x, rowBottom, TABLE_ROW_HEIGHT);

        x += SERVICE_COL_WIDTH;
        drawVerticalLine(cs, x, rowBottom, TABLE_ROW_HEIGHT);

        x += AMOUNT_COL_WIDTH;
        drawVerticalLine(cs, x, rowBottom, TABLE_ROW_HEIGHT);

        x += CURRENCY_COL_WIDTH;
        drawVerticalLine(cs, x, rowBottom, TABLE_ROW_HEIGHT);

        drawVerticalLine(cs, TABLE_START_X + TABLE_WIDTH, rowBottom, TABLE_ROW_HEIGHT);

        cs.setFont(PDType1Font.HELVETICA, FONT_SIZE);
        float textY = rowBottom + (TABLE_ROW_HEIGHT / 2) - (FONT_SIZE / 2);

        String statusColor = "SUCCESS".equalsIgnoreCase(r.getStatus()) ? SUCCESS_COLOR : ERROR_COLOR;
        setNonStrokingColor(cs, TEXT_COLOR);

        writeTextCenteredInCell(cs, r.getPaymentDateFormatted(), TABLE_START_X, DATE_COL_WIDTH, textY);

        float providerColX = TABLE_START_X + DATE_COL_WIDTH;
        writeTextCenteredInCell(cs, r.getProviderName(), providerColX, PROVIDER_COL_WIDTH, textY);

        float serviceColX = providerColX + PROVIDER_COL_WIDTH;
        writeTextCenteredInCell(cs, r.getServiceName(), serviceColX, SERVICE_COL_WIDTH, textY);

        float amountColX = serviceColX + SERVICE_COL_WIDTH;
        writeTextCenteredInCell(cs, String.format("%.2f", r.getAmount()), amountColX, AMOUNT_COL_WIDTH, textY);

        float currencyColX = amountColX + AMOUNT_COL_WIDTH;
        writeTextCenteredInCell(cs, r.getCurrency(), currencyColX, CURRENCY_COL_WIDTH, textY);

        setNonStrokingColor(cs, statusColor);
        float statusColX = currencyColX + CURRENCY_COL_WIDTH;
        writeTextCenteredInCell(cs, r.getStatus(), statusColX, STATUS_COL_WIDTH, textY);
        setNonStrokingColor(cs, TEXT_COLOR);
    }

    private void drawVerticalLine(PDPageContentStream cs,
                                  float x, float y, float height) throws IOException {
        cs.moveTo(x, y);
        cs.lineTo(x, y + height);
        cs.stroke();
    }

    private void writeTextCenteredInCell(PDPageContentStream cs,
                                         String text, float cellX, float cellWidth, float y) throws IOException {
        float textWidth = PDType1Font.HELVETICA.getStringWidth(text) / PDF_TEXT_SCALE_FACTOR * FONT_SIZE;
        float x = cellX + (cellWidth - textWidth) / 2;
        writeText(cs, text, x, y);
    }

    private void drawFooter(PDPageContentStream cs, float pageHeight) throws IOException {
        setNonStrokingColor(cs, FOOTER_COLOR);
        cs.setFont(PDType1Font.HELVETICA, FOOTER_FONT_SIZE);
        String footerText = "© 2025 JalaBank. All rights reserved.";
        float textWidth = PDType1Font.HELVETICA.getStringWidth(footerText) / PDF_TEXT_SCALE_FACTOR * FOOTER_FONT_SIZE;
        float x = (PAGE_SIZE.getWidth() - textWidth) / 2;
        writeText(cs, footerText, x, BOTTOM_MARGIN / 2);
    }

    private void setNonStrokingColor(PDPageContentStream cs, String hexColor) throws IOException {
        if (hexColor.startsWith("#") && hexColor.length() == HEX_COLOR_LENGTH) {
            int r = Integer.parseInt(hexColor.substring(RED_START_INDEX, RED_END_INDEX), HEX_BASE);
            int g = Integer.parseInt(hexColor.substring(GREEN_START_INDEX, GREEN_END_INDEX), HEX_BASE);
            int b = Integer.parseInt(hexColor.substring(BLUE_START_INDEX, BLUE_END_INDEX), HEX_BASE);
            cs.setNonStrokingColor(r, g, b);
        }
    }

    private void setNonStrokingColor(PDPageContentStream cs, Color color) throws IOException {
        cs.setNonStrokingColor(color);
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

    @FXML
    private void onExportCSV() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save CSV");
        chooser.setInitialFileName(generateFileName(".csv"));
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = chooser.showSaveDialog(exportCsvButton.getScene().getWindow());

        if (file != null) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file));
                 CSVPrinter csv = new CSVPrinter(writer,
                         CSVFormat.DEFAULT.withHeader(
                                 "PaymentDate", "Provider", "Service", "Amount", "Currency", "Status"
                         ))
            ) {
                for (var r : rows) {
                    csv.printRecord(
                            r.getPaymentDateFormatted(),
                            r.getProviderName(),
                            r.getServiceName(),
                            String.format("%.2f", r.getAmount()),
                            r.getCurrency(),
                            r.getStatus()
                    );
                }
                showAlert("CSV exported successfully.");
                closeWindow();
            } catch (IOException e) {
                showAlert("Error exporting CSV: " + e.getMessage());
            }
        }
    }

    @FXML
    private void onCancel() {
        closeWindow();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.showAndWait();
    }

    private void closeWindow() {
        Stage stage = (Stage) exportPdfButton.getScene().getWindow();
        stage.close();
    }
}
