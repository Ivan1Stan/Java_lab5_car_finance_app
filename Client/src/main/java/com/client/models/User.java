package com.client.models;

import javafx.beans.property.*;

public class User {

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty username = new SimpleStringProperty();
    private final StringProperty role = new SimpleStringProperty();

    public User(int id, String username, String role) {
        this.id.set(id);
        this.username.set(username);
        this.role.set(role);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getUsername() { return username.get(); }
    public StringProperty usernameProperty() { return username; }

    public String getRole() { return role.get(); }
    public StringProperty roleProperty() { return role; }
}
