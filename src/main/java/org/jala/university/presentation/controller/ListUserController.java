package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.service.UserService;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.commons.presentation.ViewSwitcher;
import org.jala.university.domain.entity.UserRole;
import org.jala.university.domain.entity.UserStatus;
import org.jala.university.presentation.ExternalPaymentView;
import org.jala.university.presentation.util.AlertHelper;

import java.util.List;

/**
 * Controller for managing and displaying the user list.
 * Supports filtering, searching, and navigation to user creation or editing.
 */
public final class ListUserController extends BaseController {
    @FXML private TableView<UserDto> usersTable;
    @FXML private TableColumn<UserDto, String> nameColumn;
    @FXML private TableColumn<UserDto, String> surnameColumn;
    @FXML private TableColumn<UserDto, String> emailColumn;
    @FXML private TableColumn<UserDto, String> roleColumn;
    @FXML private TableColumn<UserDto, String> statusColumn;
    @FXML private ComboBox<UserStatus> comboBoxStatus;
    @FXML private ComboBox<UserRole> comboBoxRol;
    @FXML private TextField searchText;

    private final UserService userService = ServiceFactoryExternalPayment.userService();
    public static UserDto selectedUserForEdit;

    @FXML
    public void initialize() {
        comboBoxStatus.getItems().addAll(UserStatus.values());
        comboBoxRol.getItems().addAll(UserRole.values());
        configureTableColumns();
        loadUsers();
    }

    private void configureTableColumns() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        surnameColumn.setCellValueFactory(new PropertyValueFactory<>("surname"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void loadUsers() {
        usersTable.setItems(FXCollections.observableArrayList(userService.getAllUsers()));
    }

    private void loadUsers(List<UserDto> users) {
        usersTable.setItems(FXCollections.observableArrayList(users));
    }

    private void loadUsers(UserDto user) {
        usersTable.setItems(FXCollections.observableArrayList(user));
    }

    @FXML
    private void onEditUser() {
        selectedUserForEdit = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUserForEdit != null) {
            ViewSwitcher.switchTo(ExternalPaymentView.EDIT_USER.getView());
        } else {
            showAlert(Alert.AlertType.WARNING, "Please select a user");
        }
    }

    @FXML
    private void onDeleteUser() {
        UserDto selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            userService.deleteUser(selected.getId());
            loadUsers();
            showAlert(Alert.AlertType.INFORMATION, "User successfully deleted");
        } else {
            showAlert(Alert.AlertType.WARNING, "Please select a user");
        }
    }

    @FXML
    private void onAdminMenu() {
        ViewSwitcher.switchTo(ExternalPaymentView.ADMIN_MENU.getView());
    }

    @FXML
    private void onCreateUser() {
        ViewSwitcher.switchTo(ExternalPaymentView.SIGNUP.getView());
    }

    @FXML
    private void searchEvent() {
        if (searchText.getText().isEmpty()) {
            loadUsers();
            comboBoxRol.getSelectionModel().clearSelection();
            comboBoxStatus.getSelectionModel().clearSelection();
        } else {
            loadUsers(userService.findByNameSurnameEmail(searchText.getText()));
            searchText.clear();
        }
    }

    @FXML
    private void rolComboboxEvent(ActionEvent actionEvent) {
        if (actionEvent.getSource().equals(comboBoxRol)) {
            loadUsers(userService.getFilterUsersRol(comboBoxRol.getValue()));
        }
    }

    @FXML
    private void statusComboboxEvent(ActionEvent actionEvent) {
        if (actionEvent.getSource().equals(comboBoxStatus)) {
            loadUsers(userService.getFilterUsersStatus(comboBoxStatus.getValue()));
        }
    }

    @FXML
    private void txtKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            searchEvent();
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
