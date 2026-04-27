package com.client.controllers;

import com.client.dto.CarDto;
import com.client.models.Car;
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



public class CarsController {

    @FXML private TableView<Car> tableCars;
    @FXML private TableColumn<Car, Integer> colId;
    @FXML private TableColumn<Car, String> colBrand;
    @FXML private TableColumn<Car, String> colModel;
    @FXML private TableColumn<Car, Integer> colYear;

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
        colBrand.setCellValueFactory(c -> c.getValue().brandProperty());
        colModel.setCellValueFactory(c -> c.getValue().modelProperty());
        colYear.setCellValueFactory(c -> c.getValue().yearProperty().asObject());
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

        loadCars();
    }

    private void loadCars() {
        Request req = new Request(Operation.GET_ALL_CARS, null);
        Response resp = serverClient.sendRequest(req);

        if (!resp.isSuccess()) {
            showError(resp.getMessage());
            return;
        }

        CarDto[] dtos = gson.fromJson(resp.getData(), CarDto[].class);

        ObservableList<Car> list = FXCollections.observableArrayList();
        for (CarDto dto : dtos) {
            list.add(new Car(
                    dto.getId(),
                    dto.getBrand(),
                    dto.getModel(),
                    dto.getYear()
            ));
        }

        tableCars.setItems(list);
    }


    private void openAddCar() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/AddCarView.fxml"));
            Parent root = loader.load();

            AddCarController controller = loader.getController();
            controller.init(serverClient, this::loadCars);

            Stage stage = new Stage();
            stage.setTitle("Добавить автомобиль");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void openEditCar() {
        Car selected = tableCars.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Выберите автомобиль");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/EditCarView.fxml"));
            Parent root = loader.load();

            EditCarController controller = loader.getController();
            controller.init(serverClient, selected, this::loadCars);

            Stage stage = new Stage();
            stage.setTitle("Редактировать автомобиль");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Ошибка открытия окна: " + e.getMessage());
        }
    }


    private void deleteCarInternal() {
        Car selected = tableCars.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Выберите автомобиль");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить автомобиль: " + selected.getBrand() + " " + selected.getModel() + "?",
                ButtonType.YES, ButtonType.NO);

        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        Request req = new Request(Operation.DELETE_CAR, String.valueOf(selected.getId()));
        Response resp = serverClient.sendRequest(req);

        if (!resp.isSuccess()) {
            showError(resp.getMessage());
            return;
        }

        loadCars();
    }




    @FXML
    public void addCar() {
        openAddCar();
    }


    @FXML
    public void editCar() {
        openEditCar();
    }


    @FXML
    public void deleteCar() {
        deleteCarInternal();
    }


    @FXML
    public void refreshCars() {
        loadCars();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }
}
