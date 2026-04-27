package com.server.network;

import com.server.enums.Operation;
import com.server.exceptions.ResponseException;
import lombok.Getter;

import java.io.*;
import java.net.Socket;

public class ServerClient {

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    @Getter
    private boolean connected = false;

    private final String host;
    private final int port;

    public ServerClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect() {
        try {
            System.out.println("CONNECT CALLED");
            socket = new Socket(host, port);

            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            System.out.println("SOCKET CREATED");
            connected = true;
            System.out.println("CONNECTED SUCCESSFULLY");

        } catch (IOException e) {
            connected = false;
            throw new ResponseException("Не удалось подключиться к серверу: " + e.getMessage());
        }
    }

    public Response sendRequest(Request request) {
        if (!connected) {
            throw new ResponseException("Нет подключения к серверу");
        }

        try {
            // отправляем запрос
            out.writeObject(request);
            out.flush();

            // получаем ответ
            Object obj = in.readObject();

            if (obj instanceof Response response) {
                return response;
            } else {
                throw new ResponseException("Некорректный ответ от сервера");
            }

        } catch (IOException | ClassNotFoundException e) {
            connected = false;
            throw new ResponseException("Ошибка при обмене данными: " + e.getMessage());
        }
    }

    public void disconnect() {
        if (!connected) return;

        try {
            // отправляем серверу команду DISCONNECT
            Request req = new Request(Operation.DISCONNECT, null);
            out.writeObject(req);
            out.flush();

        } catch (Exception ignored) {
        }

        try {
            socket.close();
        } catch (IOException ignored) {
        }

        connected = false;
    }
}
