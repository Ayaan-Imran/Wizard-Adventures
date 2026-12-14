package org.uob.a2.gameobjects;
import java.util.ArrayList;
import java.util.Objects;

public class Room extends GameObject {
    private ArrayList<String> displayArray;
    private ArrayList<Exit> exits;
    private ArrayList<Item> items;
    private ArrayList<Npc> npcs;
    private ArrayList<Machine> machines;
    private boolean isVisited;

    // Constructor
    public Room(String name, String description) {
        // Since Rooms are read from the file, the displayArray is unknown at the time of instantiation        
        super(name, description);
        displayArray = new ArrayList<>();
        exits = new ArrayList<>();
        items = new ArrayList<>();
        npcs = new ArrayList<>();
        machines = new ArrayList<>();
        isVisited = false;
    }

    // Get methods
    public Machine getMachine(String name) {
        for (Machine machine : this.machines) {
            if (name.equals(machine.getName())) return machine;
        }
        return null;
    }

    public ArrayList<Exit> getExits() { return this.exits; }
    public ArrayList<Item> getItems() { return this.items; }
    public ArrayList<Npc> getNpcs() { return this.npcs; }
    public ArrayList<Machine> getMachines() { return this.machines; }
    public ArrayList<String> getDisplayArray() { return this.displayArray; }
    public boolean getVisited() { return isVisited; }

    // Set methods
    public void setDisplayArray(ArrayList<String> displayArray) { 
        // Can be used to change the locked state after instantiation
        ArrayList<String> tempDisplayArray = new ArrayList<>();
        for (int i = 0; i < displayArray.size(); i++) {
            tempDisplayArray.add(displayArray.get(i).replace("#", "\\"));
        } 

        this.displayArray = tempDisplayArray;
   }

    public void setVisited(boolean isVisited) { this.isVisited = isVisited; }
    public void setName(String name) { this.name = name; }

    // Default methods
    @Override
    public String toString() {
        String response = String.format(
            "You are in the %s room\nDescription: %s\n", 
            getName(),
            getDescription()
        );

        // Exits
        int numberOfExits = getExits().size();
        String exitVerb = (numberOfExits == 1) ? "is" : "are";
        String exitNoun = (numberOfExits == 1) ? "exit" : "exits";
        response += String.format("There %s %d %s in this room\n", exitVerb, numberOfExits, exitNoun);
        for (int i = 0; i < numberOfExits; i++) {
            String lockedText = getExits().get(i).isLocked() ? "locked" : "open";
            response += String.format("%d. %s, which is %s\n", i + 1, getExits().get(i).getName(), lockedText);
        }

        // Items
        int numberOfItems = getItems().size();
        String itemVerb = (numberOfItems == 1) ? "is" : "are";
        String itemNoun = (numberOfItems == 1) ? "item" : "items";
        response += String.format("There %s %d %s in this room\n", itemVerb, numberOfItems, itemNoun);
        for (int i = 0; i < numberOfItems; i++) {
            response += String.format("%d. %s\n", i + 1, getItems().get(i).getName());
        }

        // NPCs
        int numberOfNpcs = getNpcs().size();
        String npcVerb = (numberOfNpcs == 1) ? "is" : "are";
        String npcNoun = (numberOfNpcs == 1) ? "NPC" : "NPCs";
        response += String.format("There %s %d %s in this room\n", npcVerb, numberOfNpcs, npcNoun);
        for (int i = 0; i < numberOfNpcs; i++) {
            response += String.format("%d. %s\n", i + 1, getNpcs().get(i).getName());
        }

        // Machines
        int numberOfMachines = getMachines().size();
        String machineVerb = (numberOfMachines == 1) ? "is" : "are";
        String machineNoun = (numberOfMachines == 1) ? "machine" : "machines";
        response += String.format("There %s %d %s in this room\n", machineVerb, numberOfMachines, machineNoun);
        for (int i = 0; i < numberOfMachines; i++) {
            response += String.format("%d. %s\n", i + 1, getMachines().get(i).getName());
        }

        return response;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Room other)) return false;
        return Objects.equals(getName(), other.getName());
    }

    @Override
    public int hashCode() { return Objects.hashCode(getName()); }

    // Custom methods
    public void addExit(Exit exit) { this.exits.add(exit); }
    public void addNpc(Npc npc) { this.npcs.add(npc); }
    public void addItem(Item item) { this.items.add(item); }
    public void addMachine(Machine machine) { this.machines.add(machine); }
    public void removeItem(Item item) { this.items.remove(item); }
}

// Milestone 2