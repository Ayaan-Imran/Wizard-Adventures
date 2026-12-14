package org.uob.a2.gameobjects;
import java.util.ArrayList;

public class Key extends Item {
    private final Exit target;

    // Constructor
    public Key(String name, String description, Room usedIn, String usedText, Exit target) {
        super(name, description, usedIn, usedText);
        this.target = target;
    }

    // Get methods
    public Exit getTarget() { return target; }

    // Custom methods
    @Override
    public String operate(GameMap map) {
        Room dest = getTarget().getDestination();

        // Confirm that the currentRoom has an exit that is locked and leads to dest
        ArrayList<Exit> validExits = new ArrayList<>();
        for (Exit e : map.getCurrentRoom().getExits()) 
            if (e.getDestination().equals(dest)) validExits.add(e);
        

        if (validExits.isEmpty()) return "[Error] You cannot use this key in " + map.getCurrentRoom().getName();

        boolean lockedState = false;
        for (Exit e : validExits) {
            if (e.isLocked()) {
                lockedState = true;
                break;
            }
        }

        if (!lockedState) return "[Error] You cannot use this key in " + map.getCurrentRoom().getName();

        boolean unlockPerformed = false;
        for (Room room : map.getRooms()) {
            for (Exit e : room.getExits()) {
                if (e.getDestination().equals(dest)) {
                    e.setLocked(false);
                    unlockPerformed = true;
                }
            }
        }

        if (unlockPerformed) map.getScoreObj().setScore("unlock");
        else return "[Error] You cannot use this key in " + map.getCurrentRoom().getName();

        return getUsedText();
    }
}

// Milestone 2