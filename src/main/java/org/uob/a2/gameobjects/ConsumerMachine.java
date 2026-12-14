package org.uob.a2.gameobjects;
import org.uob.a2.simulation.Consumer;

public class ConsumerMachine extends Machine implements Consumer {
    private final String resourceName;
    private final int resourceAmount;

    // Constructor
    public ConsumerMachine(String name, String description, boolean isOn, String resourceName, int resourceAmount) { 
        super(name, description, isOn);
        this.resourceName = resourceName;
        this.resourceAmount = resourceAmount;
    }

    // Method from Consumer interface
    @Override
    public String consume(GameMap map) { return operate(map); }

    // Method from parent class Machine
    @Override
    protected String operate(GameMap map) { 
        int currentResourceAmount = map.getResourceAmount(this.resourceName);
        if (currentResourceAmount >= this.resourceAmount) {
            return map.addResource(this.resourceName, this.resourceAmount * -1); 
        } else {
            return String.format("%s: %s", this.resourceName, currentResourceAmount);
        }
    } 
}

// Milestone 2