package org.uob.a2.gameobjects;

public class ScoreBooster extends Item {
    private int awPoints;
    
    // Constructor
    public ScoreBooster(String name, String description, Room usedIn, String usedText, int awPoints) {
        super(name, description, usedIn, usedText);
        this.awPoints = awPoints;
    }

    // Get methods
    public int getAwardedPoints() { return this.awPoints; }
    
    // Custom methods
    @Override
    public String operate(GameMap map) {
        map.getScoreObj().addScore(getAwardedPoints());
        return getUsedText();
    }
}

// Milestone 2