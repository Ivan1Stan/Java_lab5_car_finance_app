package com.client.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import com.google.gson.Gson;

import com.client.dto.UserDto;
import com.client.gui.utils.HashUtil;
import com.server.enums.Operation;
import com.server.network.Request;
import com.server.network.Response;
import com.server.network.ServerClient;

import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;


public class RegistrationController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private PasswordField txtPasswordRepeat;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPhone;
    @FXML private Label lblError;

    private final Gson gson = new Gson();


    @FXML
    private void register() {
        lblError.setVisible(false);


        String username = txtUsername.getText();
        String pass1 = txtPassword.getText();
        String pass2 = txtPasswordRepeat.getText();
        String email = txtEmail.getText();
        String phone = txtPhone.getText();

        if (username.isEmpty() || pass1.isEmpty() || pass2.isEmpty()) {
            lblError.setText("Заполните обязательные поля");
            lblError.setVisible(true);
            return;
        }

        if (!pass1.equals(pass2)) {
            lblError.setText("Пароли не совпадают");
            lblError.setVisible(true);
            return;
        }

        try {
            // Подключаемся к серверу
            ServerClient client = new ServerClient("localhost", 1234);
            client.connect();

            // Хэшируем пароль
            String passwordHash = HashUtil.sha256(pass1);

            UserDto dto = new UserDto();
            dto.setUsername(username);
            dto.setPasswordHash(passwordHash);
            dto.setEmail(email);
            dto.setPhone(phone);

            String json = gson.toJson(dto);

            Request req = new Request(Operation.REGISTER, json);
            Response resp = client.sendRequest(req);

            if (!resp.isSuccess()) {
                lblError.setText(resp.getMessage());
                lblError.setVisible(true);
                return;
            }

            autoLogin(username, passwordHash);

        } catch (Exception e) {
            lblError.setText("Ошибка: " + e.getMessage());
            lblError.setVisible(true);
        }
    }



    private void autoLogin(String username, String passwordHash) {
        try {
            ServerClient client = new ServerClient("localhost", 1234);
            client.connect();

            // Формируем строку как в LoginController
            String data = username + ";" + passwordHash;

            Request req = new Request(Operation.LOGIN, data);
            Response resp = client.sendRequest(req);

            if (!resp.isSuccess()) {
                lblError.setText("Ошибка авто-входа: " + resp.getMessage());
                lblError.setVisible(true);
                return;
            }

            // Получаем UserDto
            UserDto user = gson.fromJson(resp.getData(), UserDto.class);

            // Загружаем главное окно
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/MainView.fxml"));
            Parent root = loader.load();

            // Передаём пользователя в MainController
            MainController controller = loader.getController();

            controller.init(client, user);

            Stage stage = new Stage();
            stage.setTitle("Главное окно");
            stage.setScene(new Scene(root));
            stage.show();

            // Закрываем окно регистрации
            ((Stage) txtUsername.getScene().getWindow()).close();

        } catch (Exception e) {
            lblError.setText("Ошибка авто-входа: " + e.getMessage());
            lblError.setVisible(true);
        }
    }




    @FXML
    private void back() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/LoginView.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Авторизация");
            stage.setScene(new Scene(root));
            stage.show();

            ((Stage) txtUsername.getScene().getWindow()).close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
