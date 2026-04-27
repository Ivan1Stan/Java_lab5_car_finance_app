package com.server.controllers;

import com.google.gson.Gson;
import com.server.data.DataStore;
import com.server.models.Contract;
import com.server.network.Request;
import com.server.network.Response;
import com.server.exceptions.ResponseException;

public class ContractController {

    private final Gson gson = new Gson();

    public ContractController() {
        // DBConnection больше не нужен
    }

    // ---------------- CREATE ----------------
    public Response createContract(Request request) {
        try {
            Contract contract = gson.fromJson(request.getData(), Contract.class);

            // Генерация ID
            int newId = DataStore.contracts.size() + 1;
            contract.setId(newId);

            DataStore.contracts.add(contract);

            return new Response(true, "Контракт создан", null);

        } catch (Exception e) {
            throw new ResponseException("Ошибка создания контракта: " + e.getMessage());
        }
    }

    // ---------------- READ ----------------
    public Response readContract(Request request) {
        try {
            int id = Integer.parseInt(request.getData());

            Contract contract = DataStore.contracts.stream()
                    .filter(c -> c.getId() == id)
                    .findFirst()
                    .orElse(null);

            if (contract == null) {
                return new Response(false, "Контракт не найден", null);
            }

            return new Response(true, "OK", gson.toJson(contract));

        } catch (Exception e) {
            throw new ResponseException("Ошибка чтения контракта: " + e.getMessage());
        }
    }

    // ---------------- UPDATE ----------------
    public Response updateContract(Request request) {
        try {
            Contract updated = gson.fromJson(request.getData(), Contract.class);

            Contract contract = DataStore.contracts.stream()
                    .filter(c -> c.getId() == updated.getId())
                    .findFirst()
                    .orElse(null);

            if (contract == null) {
                return new Response(false, "Контракт не найден", null);
            }

            contract.setClientId(updated.getClientId());
            contract.setCarId(updated.getCarId());
            contract.setStartDate(updated.getStartDate());
            contract.setEndDate(updated.getEndDate());
            contract.setTotalPrice(updated.getTotalPrice());

            return new Response(true, "Контракт обновлён", null);

        } catch (Exception e) {
            throw new ResponseException("Ошибка обновления контракта: " + e.getMessage());
        }
    }

    // ---------------- DELETE ----------------
    public Response deleteContract(Request request) {
        try {
            int id = Integer.parseInt(request.getData());

            boolean removed = DataStore.contracts.removeIf(c -> c.getId() == id);

            if (!removed) {
                return new Response(false, "Контракт не найден", null);
            }

            return new Response(true, "Контракт удалён", null);

        } catch (Exception e) {
            throw new ResponseException("Ошибка удаления контракта: " + e.getMessage());
        }
    }

    // ---------------- GET ALL ----------------
    public Response getAllContracts() {
        try {
            return new Response(true, "OK", gson.toJson(DataStore.contracts));

        } catch (Exception e) {
            throw new ResponseException("Ошибка получения списка контрактов: " + e.getMessage());
        }
    }
}