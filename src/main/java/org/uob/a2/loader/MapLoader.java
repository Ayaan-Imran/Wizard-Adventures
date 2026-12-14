package org.uob.a2.loader;
import org.uob.a2.gameobjects.*;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

public class MapLoader {
    private final String layoutFile;
    private final String contentFile;
    private final String asciiFile;

    public MapLoader(String layoutFile, String contentFile) {
        this(layoutFile, contentFile, null);
    }

    public MapLoader(String layoutFile, String contentFile, String asciiFile) {
        this.layoutFile = layoutFile;
        this.contentFile = contentFile;
        this.asciiFile = asciiFile;
    }

    private ArrayList<String> readFilteredLines(String filePath) throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                lines.add(trimmed);
            }
        }
        return lines;
    }

    private ArrayList<String> readRawLines(String filePath) throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }

    private void flushRoomArt(String currentRoomId, ArrayList<String> currentArt, HashMap<String, Room> roomsById) throws MapFileException {
        if (currentRoomId == null) return;
            
        while (!currentArt.isEmpty() && currentArt.get(currentArt.size() - 1).trim().isEmpty()) {
            currentArt.remove(currentArt.size() - 1);
        }
        
        if (currentArt.isEmpty()) {
            throw new MapFileException("Empty displayArray for room: " + currentRoomId);
        }
        
        roomsById.get(currentRoomId).setDisplayArray(currentArt);
    }

    private void parseAsciiFile(String filePath, HashMap<String, Room> roomsById) throws IOException, MapFileException {
        ArrayList<String> rawLines = readRawLines(filePath);
        String currentRoomId = null;
        ArrayList<String> currentArt = new ArrayList<>();

        for (String line : rawLines) {
            String trimmed = line.trim();
            if (roomsById.containsKey(trimmed)) {
                // At a room ID line
                flushRoomArt(currentRoomId, currentArt, roomsById);
                currentRoomId = trimmed;
                currentArt = new ArrayList<>();
                
            } else if (currentRoomId != null) {
                // At an art line
                if (!trimmed.isEmpty() || !currentArt.isEmpty()) currentArt.add(line);
                
            } else if (!trimmed.isEmpty()) {
                throw new MapFileException("Unknown room header or unexpected content in ascii file: " + trimmed);
            }
        }
        
        flushRoomArt(currentRoomId, currentArt, roomsById); // Last room's art was not flushed in the last loop
    }

    private Exit findExitToRoom(HashMap<String, Room> roomsById, Room targetRoom) {
        if (targetRoom == null) return null;
        
        for (Room room : roomsById.values()) {
            for (Exit exit : room.getExits()) {
                if (targetRoom.equals(exit.getDestination())) {
                    return exit;
                }
            }
        }
        
        return null;
    }

    public GameMap load() throws IOException, MapFileException {
        ArrayList<String> layoutLines = readFilteredLines(this.layoutFile);
        ArrayList<String> contentLines = readFilteredLines(this.contentFile);

        HashMap<String, Room> roomsById = new HashMap<>();
        HashMap<String, ArrayList<Exit>> exitsByFromRoomId = new HashMap<>();
        HashMap<String, String> slotToRoomId = new HashMap<>();
        HashMap<String, String> lockedRoomToSlot = new HashMap<>();
        HashMap<String, Integer> unnamedItemSlots = new HashMap<>();
        HashMap<String, Integer> npcSlots = new HashMap<>();
        String startRoomId = null;

        // 1. Parse layout.txt
        for (String line : layoutLines) {
            String[] parts = line.split("\\s+");
            String cmd = parts[0];

            switch (cmd) {
                case "ROOM" -> {
                    if (parts.length != 2 || roomsById.containsKey(parts[1])) {
                        throw new MapFileException("Invalid or duplicate ROOM line: " + line);
                    }
                    roomsById.put(parts[1], new Room(parts[1], ""));
                }
                    
                case "START" -> {
                    if (parts.length != 2 || startRoomId != null) {
                        throw new MapFileException("Invalid or duplicate START line: " + line);
                    }
                    startRoomId = parts[1];
                }
                    
                case "EXIT" -> {
                    if (parts.length != 4) {
                        throw new MapFileException("Invalid EXIT line: " + line);
                    }
                    
                    String fromId = parts[1];
                    String dir = parts[2].toLowerCase();
                    String toId = parts[3];
                    
                    if (!dir.equals("north") && !dir.equals("south") && !dir.equals("east") && !dir.equals("west")) {
                        throw new MapFileException("Invalid EXIT direction: " + line);
                    }
                    
                    Room destPlaceholder = new Room(toId, "");
                    Exit exit = new Exit(dir, destPlaceholder);
                    exitsByFromRoomId.putIfAbsent(fromId, new ArrayList<>());
                    exitsByFromRoomId.get(fromId).add(exit);
                }
                    
                case "LOCKED" -> {
                    if (parts.length != 3) {
                        throw new MapFileException("Invalid LOCKED line: " + line);
                    }
                    lockedRoomToSlot.put(parts[1], parts[2]);
                }
                    
                case "ITEM_SLOT" -> {
                    if (parts.length == 2) {
                        unnamedItemSlots.merge(parts[1], 1, Integer::sum);
                        
                    } else if (parts.length == 3) {
                        if (slotToRoomId.containsKey(parts[2])) {
                            throw new MapFileException("Duplicate named slot: " + parts[2]);
                        }
                        slotToRoomId.put(parts[2], parts[1]);
                        
                    } else {
                        throw new MapFileException("Invalid ITEM_SLOT line: " + line);
                    }
                }
                    
                case "NPC_SLOT" -> {
                    if (parts.length != 2) {
                        throw new MapFileException("Invalid NPC_SLOT line: " + line);
                    }
                    npcSlots.merge(parts[1], 1, Integer::sum);
                }
                    
                default -> throw new MapFileException("Unknown layout keyword: " + cmd);
            }
        }

        if (startRoomId == null || !roomsById.containsKey(startRoomId)) {
            throw new MapFileException("Missing or invalid START room");
        }

        for (String lockedRoomId : lockedRoomToSlot.keySet()) {
            if (!roomsById.containsKey(lockedRoomId)) {
                throw new MapFileException("LOCKED references unknown room: " + lockedRoomId);
            }
        }

        for (String fromId : exitsByFromRoomId.keySet()) {
            Room fromRoom = roomsById.get(fromId);
            if (fromRoom == null) {
                throw new MapFileException("EXIT references unknown source room: " + fromId);
            }
            
            for (Exit exit : exitsByFromRoomId.get(fromId)) {
                // Also check that the destination room IDs match with the master Room ID array
                String destId = exit.getDestination().getName();
                Room resolvedDest = roomsById.get(destId);
                
                if (resolvedDest == null) {
                    throw new MapFileException("EXIT references unknown destination room: " + destId);
                }
                
                exit.setDestination(resolvedDest);
                if (lockedRoomToSlot.containsKey(destId)) exit.setLocked(true);
                fromRoom.addExit(exit);
            }
        }

        GameMap gameMap = new GameMap(roomsById.get(startRoomId));

        HashMap<String, Room> keySlotToLockedRoom = new HashMap<>();
        for (String lockedRoomId : lockedRoomToSlot.keySet()) {
            String slotName = lockedRoomToSlot.get(lockedRoomId);
            keySlotToLockedRoom.put(slotName, roomsById.get(lockedRoomId));
        } // Flip the HashMap lockedRoomToSlot to make the next parsing easier

        // 2. Parse content.txt
        for (String line : contentLines) {
            String[] parts = line.split(";");
            String cmd = parts[0].trim();

            switch (cmd) {
                case "ROOM" -> {
                    if (parts.length != 4) {
                        throw new MapFileException("Invalid ROOM entry: " + line);
                    }
                    
                    Room room = roomsById.get(parts[1].trim());
                    if (room == null) {
                        throw new MapFileException("Unknown room in content file: " + parts[1]);
                    }
                    
                    room.setName(parts[2].trim());
                    room.setDescription(parts[3].trim());
                }
                    
                case "ITEM" -> {
                    if (parts.length != 5) {
                        throw new MapFileException("Invalid ITEM entry: " + line);
                    }
                    
                    String targetRef = parts[1].trim();
                    String name = parts[2].trim();
                    String desc = parts[3].trim();
                    String useText = parts[4].trim();

                    if (slotToRoomId.containsKey(targetRef)) {
                        Room holderRoom = roomsById.get(slotToRoomId.get(targetRef));
                        if (keySlotToLockedRoom.containsKey(targetRef)) {
                            Room lockedTarget = keySlotToLockedRoom.get(targetRef);
                            Exit lockedExit = findExitToRoom(roomsById, lockedTarget);
                            holderRoom.addItem(new Key(name, desc, null, useText, lockedExit));
                        } else {
                            holderRoom.addItem(new Item(name, desc, holderRoom, useText));
                        }
                        
                    } else if (roomsById.containsKey(targetRef)) {
                        Room targetRoom = roomsById.get(targetRef);
                        int available = unnamedItemSlots.getOrDefault(targetRef, 0);
                        
                        if (available <= 0) {
                            throw new MapFileException("No unnamed ITEM_SLOT left in room: " + targetRef);
                        }
                        
                        unnamedItemSlots.put(targetRef, available - 1);
                        targetRoom.addItem(new Item(name, desc, targetRoom, useText));
                        
                    } else {
                        throw new MapFileException("Invalid ITEM slot or room: " + targetRef);
                    }
                }
                    
                case "NPC" -> {
                    if (parts.length != 4) {
                        throw new MapFileException("Invalid NPC entry: " + line);
                    }
                    
                    String roomId = parts[1].trim();
                    Room room = roomsById.get(roomId);
                    int slots = npcSlots.getOrDefault(roomId, 0);
                    
                    if (room == null || slots <= 0) {
                        throw new MapFileException("Invalid NPC room or no NPC_SLOT: " + line);
                    }
                    
                    npcSlots.put(roomId, slots - 1);
                    room.addNpc(new Npc(parts[2].trim(), parts[3].trim()));
                }
                    
                case "RESOURCE" -> {
                    if (parts.length != 3) {
                        throw new MapFileException("Invalid RESOURCE entry: " + line);
                    }
                    
                    String resName = parts[1].trim();
                    int amount = parseNonNegativeInt(parts[2].trim(), line);
                    gameMap.addResource(resName, amount);
                }
                    
                case "MACHINE" -> {
                    if (parts.length < 8) {
                        throw new MapFileException("Invalid MACHINE entry: " + line);
                    }
                    
                    String roomId = parts[1].trim();
                    String type = parts[2].trim().toUpperCase();
                    String name = parts[3].trim();
                    String desc = parts[4].trim();
                    boolean isOn = parseState(parts[5].trim(), line);

                    Room room = roomsById.get(roomId);
                    if (room == null) {
                        throw new MapFileException("MACHINE references unknown room: " + roomId);
                    }

                    Machine machine;
                    switch (type) {
                        case "PRODUCER" -> {
                            if (parts.length != 8) {
                                throw new MapFileException("Invalid PRODUCER line: " + line);
                            }
                            
                            String resMade = parts[6].trim();
                            int amtMade = parsePositiveInt(parts[7].trim(), line);
                            machine = new ProducerMachine(name, desc, isOn, resMade, amtMade);
                        }
                            
                        case "CONSUMER" -> {
                            if (parts.length != 8) {
                                throw new MapFileException("Invalid CONSUMER line: " + line);
                            }
                            
                            String resUsed = parts[6].trim();
                            int amtUsed = parsePositiveInt(parts[7].trim(), line);
                            machine = new ConsumerMachine(name, desc, isOn, resUsed, amtUsed);
                        }
                            
                        case "CONVERTER" -> {
                            if (parts.length != 10) {
                                throw new MapFileException("Invalid CONVERTER line: " + line);
                            }
                            
                            String resUsed = parts[6].trim();
                            int amtUsed = parsePositiveInt(parts[7].trim(), line);
                            String resMade = parts[8].trim();
                            int amtMade = parsePositiveInt(parts[9].trim(), line);
                            machine = new ConverterMachine(name, desc, isOn, resMade, resUsed, amtMade, amtUsed);
                        }
                            
                        default -> throw new MapFileException("Unknown machine type: " + type);
                    }
                    
                    room.addMachine(machine);
                }
                    
                default -> throw new MapFileException("Unknown content keyword: " + cmd);
            }
        }

        // 3. Optionally parse ASCII file
        if (this.asciiFile != null && !this.asciiFile.isBlank()) {
            parseAsciiFile(this.asciiFile, roomsById);
        }

        return gameMap;
    }

    private boolean parseState(String state, String line) throws MapFileException {
        if ("ON".equalsIgnoreCase(state)) return true;
        if ("OFF".equalsIgnoreCase(state)) return false;
        throw new MapFileException("Invalid machine state in line: " + line);
    }

    private int parseNonNegativeInt(String value, String line) throws MapFileException {
        try {
            int n = Integer.parseInt(value);
            if (n < 0) throw new MapFileException("Negative amount in line: " + line);
            return n;
            
        } catch (NumberFormatException e) {
            throw new MapFileException("Invalid number in line: " + line);
        }
    }

    private int parsePositiveInt(String value, String line) throws MapFileException {
        int n = parseNonNegativeInt(value, line);
        if (n <= 0) {
            throw new MapFileException("Amount must be greater than 0 in line: " + line);
        }
        return n;
    }
}

// Milestone 2