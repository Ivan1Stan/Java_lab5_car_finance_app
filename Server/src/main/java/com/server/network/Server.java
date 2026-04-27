package com.server.network;

import com.server.controllers.ClientController;
import com.server.controllers.CarController;
import com.server.controllers.ContractController;
import com.server.controllers.UserController;
import lombok.Getter;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    @Getter
    private boolean running = false;

    private final int port;

    // Контроллеры создаются один раз
    private final ClientController clientController = new ClientController();
    private final CarController carController = new CarController();
    private final ContractController contractController = new ContractController();
    private final UserController userController = new UserController();

    public Server(int port) {
        this.port = port;
    }

    public void start() {
        running = true;

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Сервер запущен на порту " + port);

            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("Клиент подключился: " + clientSocket.getInetAddress());

                    ClientThread worker = new ClientThread(
                            clientSocket,
                            clientController,
                            carController,
                            contractController,
                            userController
                    );

                    new Thread(worker).start();

                } catch (IOException e) {
                    System.out.println("Ошибка подключения клиента: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.out.println("Ошибка сервера: " + e.getMessage());
        }
    }
}