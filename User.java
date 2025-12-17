package model;

import java.io.Serializable;

public class User implements Serializable
{
    private String name;
    private String phone;
    private String location;

    public User(String name, String phone, String location) {
        this.name = name;
        this.phone = phone;
        this.location = location;
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getLocation() { return location; }


    public void showDetails() {
        System.out.println(this.toString());
    }

    @Override
    public String toString() {
        return "User: " + name + " | Phone: " + phone + " | City: " + location;
    }
}

