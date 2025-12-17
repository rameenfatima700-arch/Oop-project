package model;

import java.io.Serializable;

// Assuming ServiceType is an Enum
public class ServiceCategory implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name; // Service ka descriptive naam (e.g., "General Plumbing Fix")
    private ServiceType type; // Service ka enum type (e.g., ServiceType.PLUMBING)

    public ServiceCategory(String name, ServiceType type) {
        this.name = name;
        this.type = type;
    }

    /**
     * Retrieves the descriptive name of the service category.
     * YEH WOH METHOD HAI JISKI WAJAH SE ERROR AA RAHA THA.
     */
    public String getName() {
        return name;
    }

    public ServiceType getType() {
        return type;
    }

    // Yahan agar aapko aur getters/setters ya koi aur logic chahiye toh add kar sakte hain.

    @Override
    public String toString() {
        return this.name + " (" + this.type.toString() + ")";
    }
}