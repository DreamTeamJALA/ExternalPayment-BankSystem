package org.jala.university.presentation;

import lombok.Getter;
import org.jala.university.commons.presentation.View;

/**
 * Enum representing the various views available in the External Payment module.
 */
@Getter
public enum ExternalPaymentView {
    /**
     * Navigation/Menu Views.
     */
    MAIN("fxml/main-view.fxml"),
    ADMIN_MENU("fxml/admin-menu.fxml"),
    EMPLOYEE_MENU("fxml/employee-menu.fxml"),
    CLIENT_MENU("fxml/client-menu.fxml"),

    /**
     * Authentication Views.
     */
    LOGIN("fxml/login.fxml"),
    SIGNUP("fxml/signup.fxml"),

    /**
     * User Management Views.
     */

    LIST_USERS("fxml/list-users.fxml"),
    EDIT_USER("fxml/edit-user.fxml"),

    /**
     * Service Management Views.
     */
    ADD_SERVICE("fxml/add-service.fxml"),
    MODIFY_SERVICE("fxml/edit-service.fxml"),
    ADD_PROVIDER("fxml/add-provider.fxml"),
    MODIFY_PROVIDER("fxml/edit-provider.fxml");

    private final View view;
    /**
     * Constructs an ExternalPaymentView with the specified FXML file path.
     *
     * @param fileName the path to the FXML file for this view.
     */
    ExternalPaymentView(String fileName) {
        this.view = new View(fileName);
    }

}
