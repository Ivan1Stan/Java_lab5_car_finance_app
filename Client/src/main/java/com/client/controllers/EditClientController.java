package com.client.controllers;

import com.client.models.Client;
import com.google.gson.Gson;
import com.server.enums.Operation;
import com.server.network.Request;
import com.server.network.Response;
import com.server.network.ServerClient;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import com.client.dto.ClientDto;

public class EditClientController {

    @FXML private TextField txtName;
    @FXML private TextField txtPhone;
    @FXML private TextField txtEmail;
    @FXML private Button btnSave;
    @FXML private Button btnCancel;

    private final Gson gson = new Gson();
    private ServerClient serverClient;
    private Runnable onSuccess;
    private Client client;

    public void init(ServerClient serverClient, Client client, Runnable onSuccess) {
        this.serverClient = serverClient;
        this.client = client;
        this.onSuccess = onSuccess;

        txtName.setText(client.getName());
        txtPhone.setText(client.getPhone());
        txtEmail.setText(client.getEmail());
    }

    @FXML
    public void initialize() {
        btnSave.setOnAction(e -> saveClient());
        btnCancel.setOnAction(e -> close());
    }


    private void saveClient() {
        ClientDto dto = new ClientDto(
                client.getId(),
                txtName.getText(),
                txtPhone.getText(),
                txtEmail.getText()
        );

        String json = gson.toJson(dto);

        Request req = new Request(Operation.UPDATE_CLIENT, json);
        Response resp = serverClient.sendRequest(req);

        if (resp.isSuccess()) {
            onSuccess.run(); // обновляем таблицу
            close();
        } else {
            showError(resp.getMessage());
        }
    }


    private void close() {
        ((Stage) txtName.getScene().getWindow()).close();
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }
}
