package org.uob.a2.parser;

import org.uob.a2.gameobjects.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.ArrayList;

public class Parser {
    private final String pwd = "5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8";
    private final String adminPrependText = "\033[1m[ADMIN]\033[0m ";
    private boolean isAdmin = false;

    public Parser() {}

    // Custom methods
    public String extractCmdPrompt(String[] inputSep) {
        String name = "";
        for (int i = 1; i < inputSep.length; i++) 
            name += (i == 1 ? "" : " ") + inputSep[i];

        return name;        
    }

    public boolean verifyPwd(String attempt) {
        String hashedAttempt = "";
        
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(attempt.getBytes(StandardCharsets.UTF_8));
            hashedAttempt = HexFormat.of().formatHex(hashBytes);
            
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }

        if (hashedAttempt.equals(this.pwd)) this.isAdmin = true;
        return hashedAttempt.equals(this.pwd);
        
    }
    
    public String parse(GameMap map, String input) {
        String[] inputSep = input.toLowerCase().split("\\s+");
        String returnString = "[Error] Invalid command entered!"; 

        if (input.trim().isEmpty()) return "";
        
        if (inputSep[0].equals("move")) {
            // move <direction>
            String directionName = "";
            boolean isOnlyMove = false;

            if (inputSep.length > 1) {
                directionName = extractCmdPrompt(inputSep);
            } else {
                isOnlyMove = true;
            }

            if (isOnlyMove) {
                returnString = "[Error] You have not specified a direction";
            } else {
                Exit validExit = null;
                for (Exit exit : map.getCurrentRoom().getExits()) {
                    if (exit.getName().equalsIgnoreCase(directionName)) { 
                        validExit = exit;
                        break;
                    }
                }

                if (validExit != null) {
                    if (validExit.isLocked()) {
                        returnString = String.format("[-] %s is locked", validExit.getName());
                    } else {
                        // Only case where the player moves the room
                        returnString = String.format("[+] Using the %s exit", validExit.getName());
                        map.setCurrentRoom(validExit.getDestination());
                        returnString += "\n" + map.runTick();
                    }
                } else {
                    returnString = String.format("[Error] %s exit does not exist / leads to another room", directionName);
                }
            }
        }
        
        else if (inputSep[0].equals("look") && inputSep.length == 1) {
            // look
            returnString = map.getCurrentRoom().toString();
        } 

        else if (inputSep[0].equals("look") && inputSep.length != 1) {
            // look <item> || look <machine>
            String name = extractCmdPrompt(inputSep);

            // Player could be referencing to an item
            Item validItem = null;
            for (Item item : map.getCurrentRoom().getItems()) {
                if (item.getName().equalsIgnoreCase(name)) {
                    validItem = item;
                    break;
                }
            }

            // Player could be referencing to a machine
            Machine validMachine = map.getCurrentRoom().getMachine(name);

            if (validItem != null) {
                returnString = validItem.getDescription();
                
            } else if (validMachine != null) {
                returnString = validMachine.getDescription();
                
            } else {
                returnString = String.format("[Error] %s does not exist in this room!", name);
            } 
        }

        else if (inputSep[0].equals("take") || inputSep[0].equals("get")) {
            // take <item> || get <item>
            String itemName = "";
            boolean isOnlyTake = false;
            
            if (inputSep.length > 1) {
                itemName = extractCmdPrompt(inputSep);
            } else {
                isOnlyTake = true;
            }

            if (isOnlyTake) {
                returnString = "[Error] You have not specified an item name";
            } else {
                Item validItem = null;
                for (Item item : map.getCurrentRoom().getItems()) {
                    if (item.getName().equalsIgnoreCase(itemName)) {
                        validItem = item;
                        break;
                    }
                }

                if (validItem != null) {
                    map.getCurrentRoom().removeItem(validItem);
                    map.getPlayer().addItem(validItem);
                    returnString = String.format("[+] Took the %s", itemName);
                    returnString += "\n" + map.runTick();
                    
                } else {
                    returnString = String.format("[Error] %s item does not exist in this room", itemName);
                }
            }   
        }

        else if (inputSep[0].equals("inventory") && inputSep.length == 1) {
            // inventory
            if (map.getPlayer().getFormattedInventory().length == 0) {
                returnString = "[+] Inventory is empty";
                
            } else {
                returnString = "";
                for (String row : map.getPlayer().getFormattedInventory()) 
                    returnString += String.format("%s\n", row);
            }
            
        }

        else if (inputSep[0].equals("use") || inputSep[0].equals("activate")) {
            // use <item> || activate <item>
            String itemName = "";
            boolean isOnlyUse = false;
            
            if (inputSep.length > 1) {
                itemName = extractCmdPrompt(inputSep);
            } else {
                isOnlyUse = true;
            }

            if (isOnlyUse) {
                returnString = "[Error] You have not specified an item name";
                
            } else if (map.getPlayer().getFormattedInventory().length == 0) {
                returnString = "[Error] Buddy, your inventory is empty 😪";
                
            } else {
                Item validItem = null;
                for (Item item : map.getPlayer().getInventory()) {
                    if (item.getName().equalsIgnoreCase(itemName)) {
                        validItem = item;
                        break;
                    }
                }

                if (validItem != null) {
                    String response = validItem.use(map);
                    if (!response.substring(0, 7).equals("[Error]")) {
                        returnString = response + "\n" + map.runTick();
                        map.getPlayer().removeItem(validItem);
                    } else {
                        returnString = response;
                    }
                }
                else returnString = String.format("[Error] %s is not in your inventory!", itemName);
            }
        }

        else if (inputSep[0].equals("talk")) {
            // talk <npc>
            String npcName = "";
            
            if (inputSep.length > 1) {
                if (inputSep[1].equals("to")) {
                    for (int i = 2; i < inputSep.length; i++) {
                        npcName += (i == 2 ? "" : " ") + inputSep[i];
                    }
                    
                } else {
                    npcName = extractCmdPrompt(inputSep);
                }
            }

            boolean isOnlyTalk = npcName.isEmpty();
            
            Npc validNpc = null;
            for (Npc npc : map.getCurrentRoom().getNpcs()) {
                if (npc.getName().equalsIgnoreCase(npcName)) { 
                    validNpc = npc; 
                    break;
                }
            }
            
            if (validNpc != null) {
                returnString = "[+] " + validNpc.getDialogue();
                returnString += "\n" + map.runTick();
                
            } else {
                if (isOnlyTalk) {
                    returnString = "[Error] You have not specified an NPC name";
                    
                } else {
                    returnString = String.format("[Error] %s does not exist / not in this room!", npcName); 
                }
            }
        }

        else if (inputSep[0].equals("wait") && inputSep.length == 1) {
            // wait
            returnString = "[+] 1 tick proceeding...\n" + map.runTick();
        }

        else if (inputSep[0].equals("status") && inputSep.length == 1) {
            // status
            returnString = "Tick: " + map.getTickCount() + "\n" + map.formatResources();
        }
            
        else if (inputSep[0].equals("score") && inputSep.length == 1) {
            // score
            returnString = String.format("[+] Score: %s", map.getScoreObj().getScore());
        }

        else if (inputSep[0].equals("toggle")) {
            // toggle <machine>
            String machineName = "";
            boolean isOnlyToggle = false;

            if (inputSep.length > 1) {
                machineName = extractCmdPrompt(inputSep);
            } else {
                isOnlyToggle = true;
            }

            Machine validMachine = map.getCurrentRoom().getMachine(machineName);
            
            if (validMachine != null) {
                returnString = validMachine.toggle();
                returnString += "\n" + map.runTick();
                
            } else {
                if (isOnlyToggle) {
                    returnString = "[Error] You have not specified a machine name";
                    
                } else {
                    returnString = String.format("[Error] %s does not exist / not in this room!", machineName); 
                }
            }
        }

        else if (inputSep[0].equals("name")) {
            // name <player's name>
            String playerName = "";
            boolean isOnlyName = false;

            if (inputSep.length > 1) {
                for (int i = 1; i < inputSep.length; i++) {
                    String namePortion = Character.toUpperCase(inputSep[i].charAt(0)) + inputSep[i].substring(1); // Title Case
                    playerName += (i == 1 ? "" : " ") + namePortion;
                }
                
            } else {
                isOnlyName = true;
            }

            if (isOnlyName) {
                returnString = "[-] Your name is " + map.getPlayer().getName();
            } else {                
                if (playerName.length() > 50) {
                    returnString = "[Error] Your new name cannot be more than 50 characters long";
                } else {
                    map.getPlayer().setName(playerName);
                    returnString = "[+] Your new name: " + playerName;
                }
            }
        }

        else if (inputSep[0].equals("resource") && inputSep.length == 3) {
            // resource <name> <amt>
            if (!this.isAdmin) {
                returnString = "[Error] You are not an admin";
                
            } else {
                String resourceName = inputSep[1];
                String resourceAmount = inputSep[2];

                try {
                    int resourceAmountInt = Integer.parseInt(resourceAmount);
                    if (resourceAmountInt < 0) { 
                        returnString = adminPrependText + "Resource amount cannot be a negative value";
                    } else if (!map.resourceExists(resourceName)) {
                        returnString = adminPrependText + resourceName + " is not a valid resource";
                    } else {
                        returnString = adminPrependText + map.addResource(resourceName, resourceAmountInt);
                        String response = map.metEndCondition();
                        if (response != null) { returnString = response; }
                    }
                    
                } catch (NumberFormatException e) {
                    returnString = adminPrependText + "Amount specified must be an integer";
                }
            }
        }

        else if (inputSep[0].equals("unlock")) {
            // unlock <direction>
            if (!this.isAdmin) {
                returnString = "[Error] You are not an admin";
                
            } else {
                String directionName = "";
                boolean isOnlyUnlock = false;

                if (inputSep.length > 1) directionName = extractCmdPrompt(inputSep);
                else isOnlyUnlock = true;

                if (isOnlyUnlock) {
                    returnString = adminPrependText + "You have not specified a direction";
                    
                } else {
                    Exit validExit = null;
                    for (Exit exit : map.getCurrentRoom().getExits()) {
                        if (exit.getName().equalsIgnoreCase(directionName)) {
                            validExit = exit;
                            break;
                        }
                    }

                    if (validExit != null) {
                        if (!validExit.isLocked()) {
                            returnString = adminPrependText + String.format(validExit.getName() + " is already unlocked");
                        } else {
                            validExit.setLocked(false);
                            returnString = adminPrependText + String.format("Unlocked %s exit", validExit.getName());
                        }            
                        
                    } else {
                        returnString = String.format(
                            "%s%s exit does not exist in this room", 
                            adminPrependText,
                            directionName
                        );
                    }
                }
            }
        }
        
        else if (inputSep[0].equals("help") && inputSep.length == 1) {
            // help
            String[] tempArray = {
                "Command                        | Description",
                "-------------------------------+-------------------------------------------------------------------",
                "move <direction>               | To move to a different room, <direction> is the name of the exit",
                "look                           | Display information regarding the room you are in",
                "look <item>                    | Display the description of an item in the room",
                "take <item> / get <item>       | Take an item from a room and put into your inventory",
                "inventory                      | View the names of the items in your inventory",
                "use <item> / activate <item>   | To use an item",
                "talk <npc> / talk to <npc>     | Talk to an NPC and view their dialogue",
                "score                          | Display your current score",
                "name                           | Display your character's name",
                "name <player name>             | To change your character's name",
                "wait                           | To run 1 complete simulation: Producer -> Converter -> Consumer",
                "toggle <machine>               | To toggle a machine ON/OFF",
                "status                         | Displays a resource count", 
                "help                           | What you are viewing right now :)",
                "quit / exit                    | Close the game, progress is not saved"
            };

            ArrayList<String> helpArray = new ArrayList<>();
            for (String row : tempArray) helpArray.add(row);

            if (isAdmin) {
                helpArray.add(adminPrependText + "resource <name> <amt>  | Add resources to your will");
                helpArray.add(adminPrependText + "unlock <exit>          | Unlock any exit without a key");
            }

            returnString = String.join("\n", helpArray);
        }

        else if ((inputSep[0].equals("quit") || inputSep[0].equals("exit")) && inputSep.length == 1) {
            // quit || exit
            map.setRunning(false);
            returnString = "";
        }
        
        return returnString;
    }
}

// Milestone 2