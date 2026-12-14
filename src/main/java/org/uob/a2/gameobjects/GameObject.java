package org.uob.a2.gameobjects;

public abstract class GameObject {
    protected String name;
    protected String description;

    // Constructor
    public GameObject(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // Get methods
    public String getName() { return this.name; }
    public String getDescription() { return this.description; }

    // Set methods
    public void setDescription(String description) { this.description = description; }
}

// Milestone 2