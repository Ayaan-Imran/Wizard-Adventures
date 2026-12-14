package org.uob.a2.gameobjects;

public class Score {
    private int points = 100;

    private final int movePenalty = -1;
    private final int unlockingReward = 10;
    private final int boosterReward = 10;
    
    // Get methods
    public int getScore() { return points; }
    
    // Set methods
    public void setScore(String action) {
        switch (action) {
            case "move":
                this.points += this.movePenalty;
                break;
            case "unlock":
                this.points += this.unlockingReward;
                break;
            case "booster":
                this.points += this.boosterReward;
        }
    }

    public void addScore(int points) { this.points += points; }
}

// Milestone 2