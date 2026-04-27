package com.client;

import com.client.controllers.LoginController;
import com.server.network.ServerClient;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // Загружаем окно авторизации
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/client/gui/views/LoginView.fxml"));
        Parent root = loader.load();

        // Получаем контроллер
        LoginController controller = loader.getController();

        // Передаём ему ServerClient
        controller.init(new ServerClient("localhost", 1234));

        // Показываем окно
        stage.setScene(new Scene(root));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
