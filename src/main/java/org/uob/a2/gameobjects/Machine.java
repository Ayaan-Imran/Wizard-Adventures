package org.uob.a2.gameobjects;
import org.uob.a2.simulation.*;

public abstract class Machine extends GameObject implements Tickable {
    private boolean isOn;

    // Constructor
    public Machine(String name, String description, boolean isOn) {
        super(name, description);
        this.isOn = isOn;
    }

    // Get methods
    public boolean isOn() { return isOn; }

    // Set methods
    public void setOn(boolean isOn) { this.isOn = isOn; }
    
    public String toggle() {
        this.isOn = !this.isOn;
        return "[+] " + getName() + " turned " + (this.isOn ? "ON" : "OFF");
    }

    @Override
    public String tick(GameMap map) {
        if (!isOn) return "";
        return operate(map);
    }

    protected abstract String operate(GameMap map);
}

// Milestone 2