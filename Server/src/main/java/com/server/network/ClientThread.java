package com.server.network;

import com.server.controllers.CarController;
import com.server.controllers.ClientController;
import com.server.controllers.ContractController;
import com.server.controllers.UserController;
import com.server.enums.Operation;
import com.server.exceptions.ResponseException;

import java.io.*;
import java.net.Socket;

public class ClientThread implements Runnable {

    private final Socket socket;
    private final ClientController clientController;
    private final CarController carController;
    private final ContractController contractController;
    private final UserController userController;

    public ClientThread(Socket socket,
                        ClientController clientController,
                        CarController carController,
                        ContractController contractController,
                        UserController userController) {

        this.socket = socket;
        this.clientController = clientController;
        this.carController = carController;
        this.contractController = contractController;
        this.userController = userController;
    }

    @Override
    public void run() {

        try (socket) {

            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();

            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            while (true) {

                Object obj = in.readObject();

                if (!(obj instanceof Request request)) {
                    sendError(out, "Некорректный запрос");
                    continue;
                }

                if (request.getOperation() == Operation.DISCONNECT) {
                    System.out.println("Клиент отключился");
                    break;
                }

                Response response = handleRequest(request);
                out.writeObject(response);
                out.flush();
            }

        } catch (Exception e) {
            System.out.println("Клиент отключился: " + e.getMessage());
        }
    }


    private Response handleRequest(Request request) {
        try {
            return switch (request.getOperation()) {

                // CLIENTS
                case CREATE_CLIENT -> clientController.createClient(request);
                case READ_CLIENT -> clientController.readClient(request);
                case UPDATE_CLIENT -> clientController.updateClient(request);
                case DELETE_CLIENT -> clientController.deleteClient(request);
                case GET_ALL_CLIENTS -> clientController.getAllClients();

                // AUTH
                case LOGIN -> userController.login(request);
                case REGISTER -> userController.register(request);

                // CARS
                case CREATE_CAR -> carController.createCar(request);
                case READ_CAR -> carController.readCar(request);
                case UPDATE_CAR -> carController.updateCar(request);
                case DELETE_CAR -> carController.deleteCar(request);
                case GET_ALL_CARS -> carController.getAllCars();

                // CONTRACTS
                case CREATE_CONTRACT -> contractController.createContract(request);
                case READ_CONTRACT -> contractController.readContract(request);
                case UPDATE_CONTRACT -> contractController.updateContract(request);
                case DELETE_CONTRACT -> contractController.deleteContract(request);
                case GET_ALL_CONTRACTS -> contractController.getAllContracts();

                // USERS
                case CREATE_USER -> userController.createUser(request);
                case READ_USER -> new Response(false, "READ_USER не используется", null);
                case UPDATE_USER -> userController.updateUser(request);
                case DELETE_USER -> userController.deleteUser(request);
                case GET_ALL_USERS -> userController.getAllUsers();
                case GET_USER_BY_ID -> userController.getUserById(request);

                default -> new Response(false, "Операция не поддерживается", null);
            };

        } catch (ResponseException e) {
            return new Response(false, e.getMessage(), null);
        }
    }

    private void sendError(ObjectOutputStream out, String msg) {
        try {
            out.writeObject(new Response(false, msg, null));
            out.flush();
        } catch (IOException ignored) {}
    }
}