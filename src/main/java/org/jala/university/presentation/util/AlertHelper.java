package org.jala.university.presentation.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.TextInputDialog;

import java.util.Optional;

public final class AlertHelper {

    private AlertHelper() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Muestra un Alert (ERROR, WARNING, INFO, etc.) ya estilizado con tu CSS personalizado.
     *
     * @param type    Tipo de alerta (ERROR, WARNING, INFORMATION…)
     * @param title   Título de la ventana del diálogo
     * @param header  Texto del encabezado (puede ser null)
     * @param content Texto del cuerpo del mensaje
     */
    public static void showStyledAlert(
            Alert.AlertType type,
            String title,
            String header,
            String content
    ) {
        Alert alert = new Alert(type, content, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(header);

        DialogPane dialogPane = alert.getDialogPane();

        dialogPane.getStylesheets().add(
                AlertHelper.class.getResource("/css/styles.css").toExternalForm()
        );

        switch (type) {
            case ERROR -> dialogPane.getStyleClass().add("error");
            case WARNING -> dialogPane.getStyleClass().add("warning");
            case INFORMATION -> {
                if (header != null && header.toLowerCase().contains("success")) {
                    dialogPane.getStyleClass().add("success");
                } else {
                    dialogPane.getStyleClass().add("info");
                }
            }
            default -> dialogPane.getStyleClass().add("dialog-pane");
        }

        alert.showAndWait();
    }

    public static boolean showConfirmation(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(
                AlertHelper.class.getResource("/css/styles.css").toExternalForm()
        );
        dialogPane.getStyleClass().add("confirmation");

        ButtonType yesButton = new ButtonType("Yes", ButtonType.OK.getButtonData());
        ButtonType noButton = new ButtonType("No", ButtonType.CANCEL.getButtonData());

        alert.getButtonTypes().setAll(yesButton, noButton);

        return alert.showAndWait().filter(response -> response == yesButton).isPresent();
    }

    public static Optional<String> showTextConfirmation(String title, String header, String contentLabel) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        dialog.setContentText(contentLabel);

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStylesheets().add(
                AlertHelper.class.getResource("/css/styles.css").toExternalForm()
        );
        dialogPane.getStyleClass().add("confirmation");

        return dialog.showAndWait();
    }
}
