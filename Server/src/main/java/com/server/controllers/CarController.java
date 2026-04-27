package com.server.controllers;

import com.google.gson.Gson;
import com.server.data.DataStore;
import com.server.models.Car;
import com.server.network.Request;
import com.server.network.Response;
import com.server.exceptions.ResponseException;

import java.util.List;

public class CarController {

    private final Gson gson = new Gson();

    public CarController() {
        // DBConnection больше не нужен
    }

    // ---------------- CREATE ----------------
    public Response createCar(Request request) {
        try {
            Car car = gson.fromJson(request.getData(), Car.class);

            // Генерация ID
            int newId = DataStore.cars.size() + 1;
            car.setId(newId);

            DataStore.cars.add(car);

            return new Response(true, "Автомобиль добавлен", null);

        } catch (Exception e) {
            throw new ResponseException("Ошибка создания автомобиля: " + e.getMessage());
        }
    }

    // ---------------- READ ----------------
    public Response readCar(Request request) {
        try {
            int id = Integer.parseInt(request.getData());

            Car car = DataStore.cars.stream()
                    .filter(c -> c.getId() == id)
                    .findFirst()
                    .orElse(null);

            if (car == null) {
                return new Response(false, "Автомобиль не найден", null);
            }

            return new Response(true, "OK", gson.toJson(car));

        } catch (Exception e) {
            throw new ResponseException("Ошибка чтения автомобиля: " + e.getMessage());
        }
    }

    // ---------------- UPDATE ----------------
    public Response updateCar(Request request) {
        try {
            Car updated = gson.fromJson(request.getData(), Car.class);

            Car car = DataStore.cars.stream()
                    .filter(c -> c.getId() == updated.getId())
                    .findFirst()
                    .orElse(null);

            if (car == null) {
                return new Response(false, "Автомобиль не найден", null);
            }

            car.setBrand(updated.getBrand());
            car.setModel(updated.getModel());
            car.setYear(updated.getYear());
            car.setPrice(updated.getPrice());

            return new Response(true, "Автомобиль обновлён", null);

        } catch (Exception e) {
            throw new ResponseException("Ошибка обновления автомобиля: " + e.getMessage());
        }
    }

    // ---------------- DELETE ----------------
    public Response deleteCar(Request request) {
        try {
            int id = Integer.parseInt(request.getData());

            boolean removed = DataStore.cars.removeIf(c -> c.getId() == id);

            if (!removed) {
                return new Response(false, "Автомобиль не найден", null);
            }

            return new Response(true, "Автомобиль удалён", null);

        } catch (Exception e) {
            throw new ResponseException("Ошибка удаления автомобиля: " + e.getMessage());
        }
    }

    // ---------------- GET ALL ----------------
    public Response getAllCars() {
        try {
            List<Car> cars = DataStore.cars;
            return new Response(true, "OK", gson.toJson(cars));

        } catch (Exception e) {
            throw new ResponseException("Ошибка получения списка автомобилей: " + e.getMessage());
        }
    }
}