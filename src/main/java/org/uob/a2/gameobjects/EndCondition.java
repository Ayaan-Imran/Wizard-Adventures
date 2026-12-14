package org.uob.a2.gameobjects;

public interface EndCondition {

    boolean isMet(GameMap map);

    // shown to the player when this condition ends the game
    String getMessage();
}

// Milestone 2