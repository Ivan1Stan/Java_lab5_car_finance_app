package com.client.controllers;

import com.client.dto.ClientDto;
import com.client.models.Client;
import com.client.dto.UserDto;

import com.server.enums.Operation;
import com.server.network.Request;
import com.server.network.Response;
import com.server.network.ServerClient;

import com.google.gson.Gson;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class ClientsController {

    @FXML private TableView<Client> tableClients;
    @FXML private TableColumn<Client, Integer> colId;
    @FXML private TableColumn<Client, String> colName;
    @FXML private TableColumn<Client, String> colPhone;
    @FXML private TableColumn<Client, String> colEmail;

    @FXML private Button btnAdd;
    @FXML private Button btnEdit;
    @FXML private Button btnDelete;
    @FXML private Button btnRefresh;

    private final Gson gson = new Gson();

    private ServerClient serverClient;
    private UserDto user;
    private UserDto currentUser;

    @FXML
    public void initialize() {
        btnAdd.setDisable(true);
        btnEdit.setDisable(true);
        btnDelete.setDisable(true);

        colId.setCellValueFactory(c -> c.getValue().idProperty().asObject());
        colName.setCellValueFactory(c -> c.getValue().nameProperty());
        colPhone.setCellValueFactory(c -> c.getValue().phoneProperty());
        colEmail.setCellValueFactory(c -> c.getValue().emailProperty());

    }


    public void init(ServerClient serverClient, UserDto user) {
        this.serverClient = serverClient;

        String role = user.getRole();
        if (role == null) role = "";
        role = role.trim().toUpperCase();

        if (role.equals("ADMIN") || role.equals("MANAGER")) {
            btnAdd.setDisable(false);
            btnEdit.setDisable(false);
            btnDelete.setDisable(false);
        }

        loadClients();
    }

    private void openAddClient() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/AddClientView.fxml"));
            Parent root = loader.load();

            AddClientController controller = loader.getController();
            controller.init(serverClient, this::loadClients);

            Stage stage = new Stage();
            stage.setTitle("Добавить клиента");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openEditClient() {
        Client selected = tableClients.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Выберите клиента");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/EditClientView.fxml"));
            Parent root = loader.load();

            EditClientController controller = loader.getController();
            controller.init(serverClient, selected, this::loadClients);

            Stage stage = new Stage();
            stage.setTitle("Изменить клиента");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            showError("Ошибка открытия окна: " + e.getMessage());
        }
    }

    private void loadClients() {
        Request req = new Request(Operation.GET_ALL_CLIENTS, null);
        Response resp = serverClient.sendRequest(req);

        if (!resp.isSuccess()) {
            showError(resp.getMessage());
            return;
        }

        ClientDto[] dtos = gson.fromJson(resp.getData(), ClientDto[].class);

        ObservableList<Client> list = FXCollections.observableArrayList();
        for (ClientDto dto : dtos) {
            list.add(new Client(
                    dto.getId(),
                    dto.getName(),
                    dto.getPhone(),
                    dto.getEmail()
            ));
        }

        tableClients.setItems(list);
    }


    private void deleteClientInternal() {
        Client selected = tableClients.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Выберите клиента");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить клиента: " + selected.getName() + "?",
                ButtonType.YES, ButtonType.NO);

        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        Request req = new Request(Operation.DELETE_CLIENT, String.valueOf(selected.getId()));
        Response resp = serverClient.sendRequest(req);

        if (resp.isSuccess()) {
            loadClients();
        } else {
            showError(resp.getMessage());
        }
    }


    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }


    @FXML
    public void addClient() {
        openAddClient();
    }

    @FXML
    public void editClient() {
        openEditClient();
    }

    @FXML
    public void deleteClient() {
        deleteClientInternal();
    }

}

