package com.client.controllers;

import com.client.dto.UserDto;
import com.client.gui.utils.HashUtil;
import com.google.gson.Gson;
import com.server.enums.Operation;
import com.server.network.Request;
import com.server.network.Response;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import com.server.network.ServerClient;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;

    private final Gson gson = new Gson();
    private ServerClient serverClient;

    public void init(ServerClient serverClient) {
        System.out.println("INIT CALLED");

        this.serverClient = serverClient;
        this.serverClient.connect();
    }


    @FXML
    private void login() {
        try {
            String username = txtUsername.getText();
            String password = txtPassword.getText();

            String hash = HashUtil.sha256(password);

            Request req = new Request(Operation.LOGIN, username + ";" + hash);
            Response resp = serverClient.sendRequest(req);

            if (!resp.isSuccess()) {
                lblError.setText(resp.getMessage());
                lblError.setVisible(true);
                return;
            }

            UserDto user = gson.fromJson(resp.getData(), UserDto.class);

            openMainWindow(user);

        } catch (Exception e) {
            lblError.setText(e.getMessage());
            lblError.setVisible(true);
        }
    }

    @FXML
    private void register() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/RegistrationView.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Регистрация");
            stage.setScene(new Scene(root));
            stage.show();

            ((Stage) txtUsername.getScene().getWindow()).close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    private void openMainWindow(UserDto user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/MainView.fxml"));
            Parent root = loader.load();

            MainController controller = loader.getController();
            controller.init(serverClient, user);

            Stage stage = new Stage();
            stage.setTitle("Главное окно");
            stage.setScene(new Scene(root));
            stage.show();

            // закрываем окно авторизации
            ((Stage) txtUsername.getScene().getWindow()).close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}

