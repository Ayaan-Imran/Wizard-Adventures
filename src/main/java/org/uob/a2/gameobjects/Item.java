package org.uob.a2.gameobjects;
import java.util.Objects;

public class Item extends GameObject {
    private Room usedIn;
    private String usedText;

    public Item(String name, String description, Room usedIn, String usedText) {
        super(name, description);
        this.usedIn = usedIn;
        this.usedText = usedText;
    }

    // Get methods
    public String getName() { return this.name; }
    public Room getUsedIn() { return usedIn; }
    public String getUsedText() { return usedText; }

    // Custom methods
    public String use(GameMap map) {
        if (usedIn == null) return operate(map);
        if (getUsedIn().equals(map.getCurrentRoom())) return operate(map);
        return String.format(
            "[Error] You cannot use %s item in this room\n[-] %s can be used in %s\n",
            getName(),
            getName(),
            getUsedIn().getName()
        );
    }

    public String operate(GameMap map) { return usedText; }

    // Default methods
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Item other)) return false;
        return Objects.equals(getName(), other.getName());
    }

    @Override
    public int hashCode() { return Objects.hashCode(getName()); }
}

// Milestone 2