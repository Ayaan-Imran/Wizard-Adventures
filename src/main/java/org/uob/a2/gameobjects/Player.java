package org.uob.a2.gameobjects;
import java.util.ArrayList;

public class Player {
    private String name;
    private ArrayList<Item> inventory;

    public Player(String name) { 
        this.name = name; 
        this.inventory = new ArrayList<>();
    }
    
    // Get methods
    public String getName() { return this.name; }
    public ArrayList<Item> getInventory() { return this.inventory; }
    public String[] getFormattedInventory() {
        if (getInventory().isEmpty()) return new String[0];

        String[] formattedInventory = new String[getInventory().size()];
        
        for (int i = 0; i < getInventory().size(); i++) {
            formattedInventory[i] = String.format("%d. %s", i + 1, getInventory().get(i).getName());
        }

        return formattedInventory;
    }

    public Item getItem(String name) {
        if (getInventory().isEmpty()) { return null; }
        
        for (Item i : getInventory()) {
            if (i.getName().equals(name)) {
                return i;
            }
        }

        return null;
    }
    
    // Set methods
    public void setName(String name) { this.name = name; }
    
    // Custom methods
    public void addItem(Item item) { this.inventory.add(item); }
    public void removeItem(Item item) { this.inventory.remove(item); }
}

// Milestone 2