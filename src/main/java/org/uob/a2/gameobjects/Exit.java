package org.uob.a2.gameobjects;

public class Exit {
    private String name;
    private Room destination;
    private boolean locked;

    // Constructors
    public Exit(String name, Room destination) {
        // Since Exits are read from the file, the locked state is unknown at the time of instantiation
        this.name = name;
        this.destination = destination;
        this.locked = false;
    }
    
    public Exit(String name, Room destination, boolean locked) {
        // Incase the locked state is known at the time of instantiation of the exit 
        this.name = name;
        this.destination = destination;
        this.locked = locked;
    }

    // Get methods
    public String getName() { return this.name; }
    public Room getDestination() { return this.destination; }
    public boolean isLocked() { return this.locked; }

    // Set methods
    public void setName(String name) { this.name = name; }
    public void setDestination(Room destination) { this.destination = destination; }
    public void setLocked(boolean locked) { this.locked = locked; } // Can be used to change the locked state after instantiation
}

// Milestone 2