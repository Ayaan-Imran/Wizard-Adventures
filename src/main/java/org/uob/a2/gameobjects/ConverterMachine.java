package org.uob.a2.gameobjects;
import org.uob.a2.simulation.Consumer;
import org.uob.a2.simulation.Producer;

public class ConverterMachine extends Machine implements Producer, Consumer {
    private final String prodResourceName; // Name of the resource that is being produced
    private final String consResourceName; // Name of the resource that is being consumed
    private final int prodResourceAmount; // Amount of resource that will be produced if consumption happens
    private final int consResourceAmount; // Amount of resource consumed for production to happen

    // Constructor
    public ConverterMachine(String name, String description, boolean isOn, String prodResourceName, String consResourceName, int prodResourceAmount, int consResourceAmount) {
        super(name, description, isOn);
        this.prodResourceName = prodResourceName;
        this.consResourceName = consResourceName;
        this.prodResourceAmount = prodResourceAmount;
        this.consResourceAmount = consResourceAmount;
    }

    // Method from Producer and Consumer interfaces
    @Override
    public String produce(GameMap map) {
        return map.addResource(this.prodResourceName, this.prodResourceAmount);
    }

    @Override
    public String consume(GameMap map) {
        return map.addResource(this.consResourceName, this.consResourceAmount * -1);
    }

    // Method from parent class Machine
    @Override
    protected String operate(GameMap map) { 
        if (map.getResourceAmount(this.consResourceName) >= this.consResourceAmount) {
            return consume(map) + "\n" + produce(map);
        }

        return String.format(
            "%s: %s\n%s: %s", 
            this.consResourceName, 
            map.getResourceAmount(this.consResourceName),
            this.prodResourceName,
            map.getResourceAmount(this.prodResourceName)
        );
    } 
}

// Milestone 2