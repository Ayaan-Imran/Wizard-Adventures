package org.uob.a2.gameobjects;
import org.uob.a2.simulation.Producer;

public class ProducerMachine extends Machine implements Producer {
    private final String resourceName;
    private final int resourceAmount;

    // Constructor
    public ProducerMachine(String name, String description, boolean isOn, String resourceName, int resourceAmount) { 
        super(name, description, isOn); 
        this.resourceName = resourceName;
        this.resourceAmount = resourceAmount;
    }

    // Method from Producer interface
    @Override
    public String produce(GameMap map) { return operate(map); }

    // Method from parent class Machine
    @Override
    protected String operate(GameMap map) { return map.addResource(this.resourceName, this.resourceAmount); } 
}

// Milestone 2