package com.client.models;

import javafx.beans.property.*;
import com.client.dto.ClientDto;

public class Client {

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty phone = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();

    public Client() {}

    public Client(int id, String name, String phone, String email) {
        this.id.set(id);
        this.name.set(name);
        this.phone.set(phone);
        this.email.set(email);
    }

    @Override
    public String toString() {
        return name.get() + " (" + phone.get() + ")";
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getName() { return name.get(); }
    public StringProperty nameProperty() { return name; }

    public String getPhone() { return phone.get(); }
    public StringProperty phoneProperty() { return phone; }

    public String getEmail() { return email.get(); }
    public StringProperty emailProperty() { return email; }

    public static Client fromDto(ClientDto dto) {
        return new Client(dto.getId(), dto.getName(), dto.getPhone(), dto.getEmail());
    }


}
