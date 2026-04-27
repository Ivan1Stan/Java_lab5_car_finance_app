package com.client.controllers;

import com.client.dto.UserDto;
import com.client.models.User;
import java.io.IOException;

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


public class UsersController {

    @FXML private TableView<User> tableUsers;
    @FXML private TableColumn<User, Integer> colId;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colRole;

    @FXML private Button btnAdd;
    @FXML private Button btnEdit;
    @FXML private Button btnDelete;
    @FXML private Button btnRefresh;

    private ServerClient serverClient;
    private UserDto currentUser;
    private final Gson gson = new Gson();

    @FXML
    public void initialize() {
        btnAdd.setDisable(true);
        btnEdit.setDisable(true);
        btnDelete.setDisable(true);

        colId.setCellValueFactory(c -> c.getValue().idProperty().asObject());
        colUsername.setCellValueFactory(c -> c.getValue().usernameProperty());
        colRole.setCellValueFactory(c -> c.getValue().roleProperty());
    }


    public void init(ServerClient serverClient, UserDto currentUser) {
        this.serverClient = serverClient;

        String role = currentUser.getRole();
        if (role == null) role = "";
        role = role.trim().toUpperCase();

        if (role.equals("ADMIN")) {
            btnAdd.setDisable(false);
            btnEdit.setDisable(false);
            btnDelete.setDisable(false);
        }

        loadUsers();
    }




    private void loadUsers() {
        Request req = new Request(Operation.GET_ALL_USERS, null);
        Response resp = serverClient.sendRequest(req);

        if (!resp.isSuccess()) {
            showError(resp.getMessage());
            return;
        }

        UserDto[] dtos = gson.fromJson(resp.getData(), UserDto[].class);

        ObservableList<User> list = FXCollections.observableArrayList();
        for (UserDto dto : dtos) {
            list.add(new User(
                    dto.getId(),
                    dto.getUsername(),
                    dto.getRole()
            ));
        }

        tableUsers.setItems(list);
    }


    private void openAddUser() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/AddUserView.fxml"));
            Parent root = loader.load();

            AddUserController controller = loader.getController();
            controller.init(serverClient, this::loadUsers);

            Stage stage = new Stage();
            stage.setTitle("Добавить пользователя");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void openEditUser() {
        User selected = tableUsers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Выберите пользователя");
            return;
        }

        // Загружаем полный UserDto
        Request req = new Request(Operation.GET_USER_BY_ID, String.valueOf(selected.getId()));
        Response resp = serverClient.sendRequest(req);

        UserDto dto = gson.fromJson(resp.getData(), UserDto.class);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/EditUserView.fxml"));
            Parent root = loader.load();

            EditUserController controller = loader.getController();
            controller.init(serverClient, dto, this::loadUsers);

            Stage stage = new Stage();
            stage.setTitle("Редактировать пользователя");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Ошибка загрузки окна: " + e.getMessage());
        }
    }



    @FXML
    public void addUser() {
        openAddUser();
    }

    @FXML
    public void editUser() {
        openEditUser();
    }

    @FXML
    public void deleteUser() {
        System.out.println("Удалить пользователя");
    }

    @FXML
    public void refreshUsers() {
        loadUsers();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }
}
