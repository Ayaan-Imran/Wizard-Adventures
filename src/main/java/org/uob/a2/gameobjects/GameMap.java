package org.uob.a2.gameobjects;
import java.util.ArrayList;
import java.util.HashMap;

public class GameMap {
    private Room startingRoom;
    private Room currentRoom;
    private Player hooper;
    private Score score;
    private boolean isRunning;
    private boolean isVictory;
    private int tickCount;
    private ArrayList<EndCondition> endConditions;
    private HashMap<String, Integer> resources;
    
    public GameMap(Room startingRoom) {
        this.startingRoom = startingRoom;
        this.currentRoom = startingRoom;
        this.endConditions = new ArrayList<>();
        this.resources = new HashMap<>();
        this.hooper = new Player("Ayaan");
        this.score = new Score();
        this.isRunning = true;
        this.tickCount = 0;
        this.isVictory = false;

        startingRoom.setVisited(true);
    }

    // Get methods
    public boolean isRunning() { return this.isRunning; }
    public boolean isVictory() { return this.isVictory; }
    public Room getCurrentRoom() { return this.currentRoom; }
    public Room getStartingRoom() { return this.startingRoom; }
    public Player getPlayer() { return this.hooper; }
    public Score getScoreObj() { return this.score; }
    public int getResourceAmount(String resourceName) { return this.resources.getOrDefault(resourceName, 0); }
    public int getTickCount() { return this.tickCount; }

    public ArrayList<Room> getRooms() {
        ArrayList<Room> rooms = new ArrayList<>();
        ArrayList<Room> expansion = new ArrayList<>();
    
        rooms.add(getStartingRoom());
        expansion.add(getStartingRoom());
    
        while (!expansion.isEmpty()) {
            ArrayList<Room> temp = new ArrayList<>();
    
            for (Room r : expansion) {
                for (Exit e : r.getExits()) {
                    Room dest = e.getDestination();
                    if (!rooms.contains(dest) && !temp.contains(dest)) {
                        rooms.add(dest);
                        temp.add(dest);
                    }
                }
            }
    
            expansion = temp;
        }
    
        return rooms;
    }

    // Set methods
    public void setRunning(boolean running) { this.isRunning = running; }
    
    public void setCurrentRoom(Room currentRoom) {
        getScoreObj().setScore("move");
        this.currentRoom = currentRoom;
        currentRoom.setVisited(true);
    }    

    // Custom methods
    public void addEndCondition(EndCondition endCondition) { this.endConditions.add(endCondition); }

    public String addResource(String resourceName, int resourceAmount) { 
        this.resources.merge(resourceName, resourceAmount, Integer::sum); 
        return String.format("%s: %s", resourceName, this.resources.get(resourceName));
    }

    public boolean resourceExists(String resourceName) { 
        if (this.resources.get(resourceName) == null) {
            return false;
        } else {
            return true;
        }
    }

    public String formatResources() {
        String result = "";
        for (HashMap.Entry<String, Integer> entry : this.resources.entrySet()) {
            result += entry.getKey() + ": " + entry.getValue() + "\n";
        }
        
        return result;
    }
    
    public String runTick() {
        String result = "";
        ArrayList<Room> rooms = getRooms();
        ArrayList<String> changedResources = new ArrayList<>();
    
        // Producers -> Converters -> Consumers
        for (Room r : rooms) {
            for (Machine m : r.getMachines()) {
                if (m instanceof ProducerMachine) { 
                    String response = m.tick(this);
                    String[] responseSplit = response.split(":");
                    
                    if (responseSplit == null || responseSplit.length != 2) continue; // See if a resource change happened
                    if (!changedResources.contains(responseSplit[0])) changedResources.add(responseSplit[0]); 
                }
            }
        }
        
        for (Room r : rooms) {
            for (Machine m : r.getMachines()) {
                if (m instanceof ConverterMachine) {
                    String response = m.tick(this);
                    String[] responseSplit = response.split(":");

                    if (responseSplit == null || responseSplit.length != 2) continue;
                    if (!changedResources.contains(responseSplit[0])) changedResources.add(responseSplit[0]); 
                }
            }
        }
        
        for (Room r : rooms) {
            for (Machine m : r.getMachines()) {
                if (m instanceof ConsumerMachine) {
                    String response = m.tick(this);
                    String[] responseSplit = response.split(":");

                    if (responseSplit == null || responseSplit.length != 2) continue;
                    if (!changedResources.contains(responseSplit[0])) changedResources.add(responseSplit[0]); 
                }
            }
        }
        
        this.tickCount += 1;

        // Compile the resourcesUpdate into a result String
        ArrayList<String> lines = new ArrayList<>();
        for (String entry : changedResources) lines.add(entry + ": " + this.resources.get(entry));
        result = String.join("\n", lines);
        
        // Check if any of the endConditions are satisfied
        String response = metEndCondition();
        if (response != null) { result = response; }
    
        return result;
    }

    public String metEndCondition() {
        String result = null;
        
        for (EndCondition e : this.endConditions) {
            if (e.isMet(this)) {
                result = e.getMessage();
                if (e instanceof WinEndCondition) this.isVictory = true;
                else if (e instanceof LooseEndCondition) this.isVictory = false;

                this.isRunning = false;
                break;
            }
        }

        return result;
    }
}

// Milestone 2