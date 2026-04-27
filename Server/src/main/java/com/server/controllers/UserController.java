package com.server.controllers;

import com.google.gson.Gson;
import com.server.data.DataStore;
import com.server.dto.UserDto;
import com.server.exceptions.ResponseException;
import com.server.models.User;
import com.server.network.Request;
import com.server.network.Response;

public class UserController {

    private final Gson gson = new Gson();

    public UserController() {
        // DBConnection больше не нужен
    }

    // ---------------- LOGIN ----------------
    public Response login(Request request) {
        try {
            String[] parts = request.getData().split(";", 2);
            String username = parts[0];
            String passwordHash = parts[1];

            User user = DataStore.users.stream()
                    .filter(u -> u.getUsername().equals(username)
                            && u.getPasswordHash().equals(passwordHash))
                    .findFirst()
                    .orElse(null);

            if (user == null) {
                return new Response(false, "Неверный логин или пароль", null);
            }

            UserDto dto = new UserDto(
                    user.getId(),
                    user.getUsername(),
                    user.getRole()
            );

            dto.setPhone(user.getPhone());
            dto.setEmail(user.getEmail());
            dto.setBalance(user.getBalance());

            return new Response(true, "OK", gson.toJson(dto));

        } catch (Exception e) {
            throw new ResponseException("Ошибка авторизации: " + e.getMessage());
        }
    }

    // ---------------- GET ALL USERS ----------------
    public Response getAllUsers() {
        try {
            return new Response(true, "OK", gson.toJson(DataStore.users));

        } catch (Exception e) {
            throw new ResponseException("Ошибка получения списка пользователей: " + e.getMessage());
        }
    }

    // ---------------- CREATE USER ----------------
    public Response createUser(Request request) {
        try {
            UserDto dto = gson.fromJson(request.getData(), UserDto.class);

            // Проверка уникальности логина
            boolean exists = DataStore.users.stream()
                    .anyMatch(u -> u.getUsername().equals(dto.getUsername()));

            if (exists) {
                return new Response(false, "Логин уже занят", null);
            }

            int newId = DataStore.users.size() + 1;

            User user = new User(
                    newId,
                    dto.getUsername(),
                    dto.getPasswordHash(),
                    dto.getRole()
            );

            user.setPhone(dto.getPhone());
            user.setEmail(dto.getEmail());
            user.setBalance(dto.getBalance());

            DataStore.users.add(user);

            return new Response(true, "Пользователь создан", null);

        } catch (Exception e) {
            throw new ResponseException("Ошибка создания пользователя: " + e.getMessage());
        }
    }

    // ---------------- UPDATE USER ----------------
    public Response updateUser(Request request) {
        try {
            UserDto dto = gson.fromJson(request.getData(), UserDto.class);

            User user = DataStore.users.stream()
                    .filter(u -> u.getId() == dto.getId())
                    .findFirst()
                    .orElse(null);

            if (user == null) {
                return new Response(false, "Пользователь не найден", null);
            }

            user.setUsername(dto.getUsername());
            user.setRole(dto.getRole());
            user.setPhone(dto.getPhone());
            user.setEmail(dto.getEmail());
            user.setBalance(dto.getBalance());

            return new Response(true, "Пользователь обновлён", null);

        } catch (Exception e) {
            throw new ResponseException("Ошибка обновления пользователя: " + e.getMessage());
        }
    }

    // ---------------- DELETE USER ----------------
    public Response deleteUser(Request request) {
        try {
            int id = Integer.parseInt(request.getData());

            boolean removed = DataStore.users.removeIf(u -> u.getId() == id);

            if (!removed) {
                return new Response(false, "Пользователь не найден", null);
            }

            return new Response(true, "Пользователь удалён", null);

        } catch (Exception e) {
            throw new ResponseException("Ошибка удаления пользователя: " + e.getMessage());
        }
    }

    // ---------------- REGISTER ----------------
    public Response register(Request request) {
        try {
            UserDto dto = gson.fromJson(request.getData(), UserDto.class);

            if (dto.getUsername() == null || dto.getPasswordHash() == null) {
                return new Response(false, "Некорректные данные", null);
            }

            boolean exists = DataStore.users.stream()
                    .anyMatch(u -> u.getUsername().equals(dto.getUsername()));

            if (exists) {
                return new Response(false, "Логин уже занят", null);
            }

            int newId = DataStore.users.size() + 1;

            User user = new User(
                    newId,
                    dto.getUsername(),
                    dto.getPasswordHash(),
                    "GUEST"
            );

            user.setPhone(dto.getPhone());
            user.setEmail(dto.getEmail());
            user.setBalance(0.0);

            DataStore.users.add(user);

            return new Response(true, "Регистрация успешна", null);

        } catch (Exception e) {
            throw new ResponseException("Ошибка регистрации: " + e.getMessage());
        }
    }

    // ---------------- GET USER BY ID ----------------
    public Response getUserById(Request request) {
        try {
            int id = Integer.parseInt(request.getData());

            User user = DataStore.users.stream()
                    .filter(u -> u.getId() == id)
                    .findFirst()
                    .orElse(null);

            if (user == null) {
                return new Response(false, "Пользователь не найден", null);
            }

            UserDto dto = new UserDto(
                    user.getId(),
                    user.getUsername(),
                    user.getPasswordHash(),
                    user.getRole()
            );

            dto.setPhone(user.getPhone());
            dto.setEmail(user.getEmail());
            dto.setBalance(user.getBalance());

            return new Response(true, "OK", gson.toJson(dto));

        } catch (Exception e) {
            throw new ResponseException("Ошибка получения пользователя: " + e.getMessage());
        }
    }
}
