package com.client.controllers;

import com.client.dto.ContractDto;
import com.client.models.Contract;
import com.client.dto.UserDto;

import com.server.enums.Operation;
import com.server.network.Request;
import com.server.network.Response;
import com.server.network.ServerClient;

import com.google.gson.Gson;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;



public class ContractsController {

    @FXML private TableView<Contract> tableContracts;
    @FXML private TableColumn<Contract, Integer> colId;
    @FXML private TableColumn<Contract, Integer> colClientId;
    @FXML private TableColumn<Contract, Integer> colCarId;
    @FXML private TableColumn<Contract, String> colStart;
    @FXML private TableColumn<Contract, String> colEnd;
    @FXML private TableColumn<Contract, Double> colPrice;


    @FXML private Button btnAdd;
    @FXML private Button btnEdit;
    @FXML private Button btnDelete;
    @FXML private Button btnRefresh;


    private ServerClient serverClient;
    private UserDto user;
    private final Gson gson = new Gson();

    @FXML
    public void initialize() {
        btnAdd.setDisable(true);
        btnEdit.setDisable(true);
        btnDelete.setDisable(true);

        colId.setCellValueFactory(c -> c.getValue().idProperty().asObject());
        colClientId.setCellValueFactory(c -> c.getValue().clientIdProperty().asObject());
        colCarId.setCellValueFactory(c -> c.getValue().carIdProperty().asObject());
        colStart.setCellValueFactory(c -> c.getValue().startDateProperty());
        colEnd.setCellValueFactory(c -> c.getValue().endDateProperty());
        colPrice.setCellValueFactory(c -> c.getValue().priceProperty().asObject());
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

        loadContracts();
    }





    private void loadContracts() {
        Request req = new Request(Operation.GET_ALL_CONTRACTS, null);
        Response resp = serverClient.sendRequest(req);

        if (!resp.isSuccess()) {
            showError(resp.getMessage());
            return;
        }

        ContractDto[] dtos = gson.fromJson(resp.getData(), ContractDto[].class);

        ObservableList<Contract> list = FXCollections.observableArrayList();
        for (ContractDto dto : dtos) {
            list.add(new Contract(
                    dto.getId(),
                    dto.getClientId(),
                    dto.getCarId(),
                    dto.getStartDate(),
                    dto.getEndDate(),
                    dto.getPrice()
            ));
        }

        tableContracts.setItems(list);
    }


    private void openAddContract() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/AddContractView.fxml"));
            Parent root = loader.load();

            AddContractController controller = loader.getController();
            controller.init(serverClient, this::loadContracts);

            Stage stage = new Stage();
            stage.setTitle("Создать договор");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void openEditContract() {
        Contract selected = tableContracts.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Выберите договор");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/EditContractView.fxml"));
            Parent root = loader.load();

            EditContractController controller = loader.getController();
            controller.init(serverClient, selected, this::loadContracts);

            Stage stage = new Stage();
            stage.setTitle("Редактировать договор");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Ошибка открытия окна: " + e.getMessage());
        }
    }


    private void deleteContractInternal() {
        Contract selected = tableContracts.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Выберите договор");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить договор №" + selected.getId() + "?",
                ButtonType.YES, ButtonType.NO);

        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        Request req = new Request(Operation.DELETE_CONTRACT, String.valueOf(selected.getId()));
        Response resp = serverClient.sendRequest(req);

        if (!resp.isSuccess()) {
            showError(resp.getMessage());
            return;
        }

        loadContracts();
    }





    @FXML
    public void addContract() {
        openAddContract();
    }

    @FXML
    public void editContract() {
        openEditContract();
    }

    @FXML
    public void deleteContract() {
        deleteContractInternal();
    }

    @FXML
    public void refreshContracts() {
        loadContracts();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }
}
