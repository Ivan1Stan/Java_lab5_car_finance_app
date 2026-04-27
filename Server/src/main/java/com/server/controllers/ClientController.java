package com.server.controllers;

import com.google.gson.Gson;
import com.server.data.DataStore;
import com.server.models.Client;
import com.server.network.Request;
import com.server.network.Response;
import com.server.exceptions.ResponseException;

public class ClientController {

    private final Gson gson = new Gson();

    public ClientController() {
        // DBConnection больше не нужен
    }

    // ---------------- CREATE ----------------
    public Response createClient(Request request) {
        try {
            Client client = gson.fromJson(request.getData(), Client.class);

            // Генерация ID
            int newId = DataStore.clients.size() + 1;
            client.setId(newId);

            DataStore.clients.add(client);

            return new Response(true, "Клиент успешно создан", null);

        } catch (Exception e) {
            throw new ResponseException("Ошибка создания клиента: " + e.getMessage());
        }
    }

    // ---------------- READ ----------------
    public Response readClient(Request request) {
        try {
            int id = Integer.parseInt(request.getData());

            Client client = DataStore.clients.stream()
                    .filter(c -> c.getId() == id)
                    .findFirst()
                    .orElse(null);

            if (client == null) {
                return new Response(false, "Клиент не найден", null);
            }

            return new Response(true, "OK", gson.toJson(client));

        } catch (Exception e) {
            throw new ResponseException("Ошибка чтения клиента: " + e.getMessage());
        }
    }

    // ---------------- UPDATE ----------------
    public Response updateClient(Request request) {
        try {
            Client updated = gson.fromJson(request.getData(), Client.class);

            Client client = DataStore.clients.stream()
                    .filter(c -> c.getId() == updated.getId())
                    .findFirst()
                    .orElse(null);

            if (client == null) {
                return new Response(false, "Клиент не найден", null);
            }

            client.setName(updated.getName());
            client.setPhone(updated.getPhone());
            client.setEmail(updated.getEmail());

            return new Response(true, "Клиент обновлён", null);

        } catch (Exception e) {
            throw new ResponseException("Ошибка обновления клиента: " + e.getMessage());
        }
    }

    // ---------------- DELETE ----------------
    public Response deleteClient(Request request) {
        try {
            int id = Integer.parseInt(request.getData());

            boolean removed = DataStore.clients.removeIf(c -> c.getId() == id);

            if (!removed) {
                return new Response(false, "Клиент не найден", null);
            }

            return new Response(true, "Клиент удалён", null);

        } catch (Exception e) {
            throw new ResponseException("Ошибка удаления клиента: " + e.getMessage());
        }
    }

    // ---------------- GET ALL ----------------
    public Response getAllClients() {
        try {
            return new Response(true, "OK", gson.toJson(DataStore.clients));

        } catch (Exception e) {
            throw new ResponseException("Ошибка получения списка клиентов: " + e.getMessage());
        }
    }
}
