package org.uob.a2.gameobjects;

public class Npc extends GameObject {
    private String name;
    private String dialogue;
    
    public Npc(String name, String dialogue) {
        super(name, null);
        this.dialogue = dialogue;
    }

    // Get methods
    public String getDialogue() { return this.dialogue; }
        
    // Set methods
    public void setDialogue (String dialogue) { this.dialogue = dialogue; }
    
}

// Milestone 2