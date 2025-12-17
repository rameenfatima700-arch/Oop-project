package model;

import java.io.Serializable;

public class Worker extends User implements Serializable {

    private static final long serialVersionUID = 1L;
    private String skill;

    public Worker(String name, String phone, String skill, String location) {
        super(name, phone, location);
        this.skill = skill;
    }

    public String getSkill() {
        return skill;
    }

    @Override
    public String toString() {
        return "Worker: " + getName() +
                " | Skill: " + skill +
                " | Phone: " + getPhone() +
                " | City: " + getLocation();
    }
}
