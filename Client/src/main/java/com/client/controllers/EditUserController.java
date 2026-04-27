package com.client.controllers;

import com.client.dto.UserDto;
import com.client.models.User;
import com.client.gui.utils.HashUtil;

import com.google.gson.Gson;

import com.server.enums.Operation;
import com.server.network.Request;
import com.server.network.Response;
import com.server.network.ServerClient;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class EditUserController {

    @FXML private TextField txtLogin;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cbRole;
    @FXML private Button btnSave;
    @FXML private Button btnCancel;

    private ServerClient serverClient;
    private Runnable onSuccess;
    private UserDto user;

    private final Gson gson = new Gson();

    public void init(ServerClient serverClient, UserDto user, Runnable onSuccess) {
        this.serverClient = serverClient;
        this.user = user;
        this.onSuccess = onSuccess;

        txtLogin.setText(user.getUsername());
//        cbRole.getItems().addAll("admin", "manager", "user");
        cbRole.getItems().addAll("ADMIN", "MANAGER", "USER");
        cbRole.setValue(user.getRole());
    }

    @FXML
    public void initialize() {
        btnSave.setOnAction(e -> saveUser());
        btnCancel.setOnAction(e -> close());
    }

    private void saveUser() {
        String login = txtLogin.getText().trim();
        String password = txtPassword.getText().trim();
        String role = cbRole.getValue();

        if (login.isEmpty() || role == null) {
            showError("Заполните логин и роль");
            return;
        }

        String passwordHash = password.isEmpty()
                ? user.getPasswordHash()
                : HashUtil.sha256(password);

        UserDto dto = new UserDto(
                user.getId(),
                login,
                passwordHash,
                role
        );

        Request req = new Request(Operation.UPDATE_USER, gson.toJson(dto));
        Response resp = serverClient.sendRequest(req);

        if (!resp.isSuccess()) {
            showError(resp.getMessage());
            return;
        }

        if (onSuccess != null) onSuccess.run();

        close();
    }

    private void close() {
        Stage stage = (Stage) txtLogin.getScene().getWindow();
        stage.close();
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }
}
