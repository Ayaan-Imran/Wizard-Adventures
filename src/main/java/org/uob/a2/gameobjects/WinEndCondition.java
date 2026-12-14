package org.uob.a2.gameobjects;

public class WinEndCondition implements EndCondition {
    private String resourceName;
    private int threshold;
    
    public WinEndCondition(String resourceName, int threshold) {
        this.resourceName = resourceName;
        this.threshold = threshold;
    }
    
    @Override
    public boolean isMet(GameMap map) {         
        boolean allRoomsVisited = true;
        for (Room r : map.getRooms()) {
            if (!r.getVisited()) {
                allRoomsVisited = false;
                break;
            }
        }

        boolean isSatThreshold = map.getResourceAmount(resourceName) >= threshold;

        return (isSatThreshold && allRoomsVisited);
    }

    // Shown to the player when this condition ends the game
    @Override
    public String getMessage() {
        return String.format(
            "\u001B[32m[+]\u001B[0m All the rooms have been visited\n\u001B[32m[+]\u001B[0m You have enough of %s to pass\n\u001B[32m[+]\u001B[0m VICTORY!!",
            this.resourceName
        );
    }
}

// Milestone 2