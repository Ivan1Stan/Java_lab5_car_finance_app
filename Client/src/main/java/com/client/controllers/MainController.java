package com.client.controllers;

import com.client.dto.UserDto;
import com.server.network.ServerClient;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;


public class MainController {

    @FXML private Label lblTitle;

    @FXML private Button btnClients;
    @FXML private Button btnCars;
    @FXML private Button btnContracts;
    @FXML private Button btnUsers;

    private ServerClient serverClient;
    private UserDto user;


    @FXML
    public void initialize() {
    }

    public void init(ServerClient serverClient, UserDto user) {
        this.serverClient = serverClient;
        this.user = user;

        System.out.println("ROLE RAW = [" + user.getRole() + "]");


        lblTitle.setText("Добро пожаловать, " + user.getUsername());

        applyRolePermissions();
    }



    private void applyRolePermissions() {
//        System.out.println("applyRolePermissions CALLED, role = " + user.getRole());
//        System.out.println("btnUsers = " + btnUsers);

        String role = user.getRole().toUpperCase();

        switch (role) {

            case "ADMIN" -> {
                // Админ видит всё
                btnUsers.setVisible(true);
                btnContracts.setVisible(true);
                btnCars.setVisible(true);
                btnClients.setVisible(true);
            }

            case "MANAGER" -> {
                // Менеджер работает с клиентами, машинами, контрактами
                btnUsers.setVisible(false); // не управляет пользователями
                btnUsers.setManaged(false);
                btnContracts.setVisible(true);
                btnCars.setVisible(true);
                btnClients.setVisible(true);
            }

            case "USER" -> {
                // Обычный сотрудник — только просмотр
                btnUsers.setVisible(false);
                btnUsers.setManaged(false);
                btnContracts.setVisible(true);
                btnCars.setVisible(true);
                btnClients.setVisible(true);
            }


        }
    }


    @FXML
    private void logout() {
        Stage stage = (Stage) lblTitle.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void openClients() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/ClientsView.fxml"));
            Parent root = loader.load();

            ClientsController controller = loader.getController();
            controller.init(serverClient, user);

            Stage stage = new Stage();
            stage.setTitle("Клиенты");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @FXML
    public void openCars() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/CarsView.fxml"));
            Parent root = loader.load();

            CarsController controller = loader.getController();
            controller.init(serverClient, user);

            Stage stage = new Stage();
            stage.setTitle("Автомобили");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }




    @FXML
    public void openContracts() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/ContractsView.fxml"));
            Parent root = loader.load();

            ContractsController controller = loader.getController();
            controller.init(serverClient, user);

            Stage stage = new Stage();
            stage.setTitle("Договоры");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    @FXML
    public void openUsers() {

        if (!user.getRole().equals("ADMIN")) {
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/UsersView.fxml"));
            Parent root = loader.load();

            UsersController controller = loader.getController();
            controller.init(serverClient, user);

            Stage stage = new Stage();
            stage.setTitle("Пользователи");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
