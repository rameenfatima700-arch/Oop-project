package model;

import java.io.Serializable;

public class Client extends User implements Serializable
{
    public Client(String name, String phone, String location) {
        super(name, phone, location);
    }

    @Override
    public String toString() {
        return "Client: " + getName() + " | Phone: " + getPhone() + " | City: " + getLocation();
    }
}

