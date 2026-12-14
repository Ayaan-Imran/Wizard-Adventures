package org.uob.a2.gameobjects;

public class LooseEndCondition implements EndCondition {
    private String resourceName;
    private int threshold;
    private int currentResAmount;

    public LooseEndCondition(String resourceName, int threshold) {
        this.resourceName = resourceName;
        this.threshold = threshold;
    }
    
    @Override
    public boolean isMet(GameMap map) { 
        int currentResAmount = map.getResourceAmount(resourceName);
        this.currentResAmount = currentResAmount;
        
        boolean isNotSatThreshold = (currentResAmount < threshold) || (currentResAmount == 0);
        return (isNotSatThreshold);
    }

    // Shown to the player when this condition ends the game
    @Override
    public String getMessage() {
        String text = (this.currentResAmount == 0) ? "been completely depleted: " : "fallen below";
        
        return String.format(
            "\u001B[31m[!]\u001B[0m %s has %s %d\n\u001B[31m[!]\u001B[0m GAME OVER",
            this.resourceName,
            text,
            this.threshold
        );
    }    
}

// Milestone 2