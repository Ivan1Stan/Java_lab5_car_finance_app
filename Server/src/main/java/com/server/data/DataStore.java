package com.server.data;

import com.server.models.User;
import com.server.models.Client;
import com.server.models.Car;
import com.server.models.Contract;

import java.util.ArrayList;
import java.util.List;

public class DataStore {

    public static final List<User> users = new ArrayList<>();
    public static final List<Client> clients = new ArrayList<>();
    public static final List<Car> cars = new ArrayList<>();
    public static final List<Contract> contracts = new ArrayList<>();

    static {
        // ТЕСТОВЫЕ ДАННЫЕ
        users.add(new User(
                1,
                "admin",
                "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918",
                "ADMIN"
        ));

        clients.add(new Client(1, "Иванов Иван", "123456789", "ivanov@mail.com"));
        clients.add(new Client(2, "Петров Пётр", "987654321", "petrov@mail.com"));

        cars.add(new Car(1, "BMW", "850i", 2020, 50000));
        cars.add(new Car(2, "Audi", "A5", 2019, 42000));
    }
}

