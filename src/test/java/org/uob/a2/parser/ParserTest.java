package org.uob.a2.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.uob.a2.MapFiles;
import org.uob.a2.gameobjects.GameMap;

// The adventure game commands. Every test plays the small map below through
// parser.parse, so it does not matter which class does the actual work.
class ParserTest {

    @TempDir
    Path folder;

    private final Parser parser = new Parser();
    private GameMap map;

    // the lab is north of the hub, and the vault is east of the hub but locked
    private final String layout = """
        ROOM R0
        ROOM R1
        ROOM R2
        START R0
        EXIT R0 NORTH R2
        EXIT R2 SOUTH R0
        EXIT R0 EAST R1
        EXIT R1 WEST R0
        LOCKED R1 KEY_SLOT
        ITEM_SLOT R2 KEY_SLOT
        ITEM_SLOT R0
        NPC_SLOT R0
        """;

    private final String content = """
        ROOM;R0;hub;A central hub.
        ROOM;R1;vault;A locked vault.
        ROOM;R2;lab;A small lab.
        ITEM;KEY_SLOT;key;A small brass key.;The vault door clicks open.
        ITEM;R0;scanner;A handheld scanner.;It beeps.
        NPC;R0;guard;Halt!
        """;

    @BeforeEach
    void loadMap() throws Exception {
        map = MapFiles.load(folder, layout, content);
    }

    private String room() {
        return map.getCurrentRoom().getName();
    }

    // look

    @Test
    void lookTest() {
        String result = parser.parse(map, "look");

        assertTrue(result.contains("hub"));
        assertTrue(result.contains("A central hub."));
        assertTrue(result.contains("north"));
        assertTrue(result.contains("east"));
        assertTrue(result.contains("scanner"));
        assertTrue(result.contains("guard"));
    }

    @Test
    void lookItemTest() {
        assertTrue(parser.parse(map, "look scanner").contains("A handheld scanner."));
    }

    @Test
    void lookUnknownItemTest() {
        assertNotNull(parser.parse(map, "look wrench"));
    }

    // move

    @Test
    void moveTest() {
        parser.parse(map, "move north");

        assertEquals("lab", room());
    }

    @Test
    void moveMixedCaseTest() {
        parser.parse(map, "Move North");

        assertEquals("lab", room());
    }

    @Test
    void moveNoSuchExitTest() {
        assertNotNull(parser.parse(map, "move west"));
        assertEquals("hub", room());
    }

    @Test
    void moveWithoutDirectionTest() {
        assertNotNull(parser.parse(map, "move"));
        assertEquals("hub", room());
    }

    @Test
    void moveLockedExitTest() {
        parser.parse(map, "move east");

        assertEquals("hub", room());
    }

    // take and inventory

    @Test
    void takeTest() {
        parser.parse(map, "take scanner");

        assertTrue(parser.parse(map, "inventory").contains("scanner"));
        assertFalse(parser.parse(map, "look").contains("scanner"));
    }

    @Test
    void getTest() {
        parser.parse(map, "get scanner");

        assertTrue(parser.parse(map, "inventory").contains("scanner"));
    }

    @Test
    void takeUnknownItemTest() {
        assertNotNull(parser.parse(map, "take wrench"));
        assertFalse(parser.parse(map, "inventory").contains("wrench"));
    }

    // use

    @Test
    void useUnlocksRoomTest() {
        parser.parse(map, "move north");
        parser.parse(map, "take key");
        parser.parse(map, "move south");

        String result = parser.parse(map, "use key");
        parser.parse(map, "move east");

        assertTrue(result.contains("The vault door clicks open."));
        assertEquals("vault", room());
    }

    @Test
    void activateTest() {
        parser.parse(map, "move north");
        parser.parse(map, "take key");
        parser.parse(map, "move south");

        parser.parse(map, "activate key");
        parser.parse(map, "move east");

        assertEquals("vault", room());
    }

    @Test
    void useItemNotCarriedTest() {
        parser.parse(map, "use key");
        parser.parse(map, "move east");

        assertEquals("hub", room());
    }

    @Test
    void useInWrongRoomTest() {
        parser.parse(map, "move north");
        parser.parse(map, "take key");

        // the key only works in the room that has the locked exit
        parser.parse(map, "use key");
        parser.parse(map, "move south");
        parser.parse(map, "move east");

        assertEquals("hub", room());
    }

    // talk

    @Test
    void talkTest() {
        assertTrue(parser.parse(map, "talk guard").contains("Halt!"));
    }

    @Test
    void talkToTest() {
        assertTrue(parser.parse(map, "talk to guard").contains("Halt!"));
    }

    @Test
    void talkUnknownNpcTest() {
        assertNotNull(parser.parse(map, "talk wizard"));
    }

    // score

    @Test
    void scoreTest() {
        assertTrue(parser.parse(map, "score").contains("100"));
    }

    @Test
    void scoreAfterMoveTest() {
        parser.parse(map, "move north");

        assertTrue(parser.parse(map, "score").contains("99"));
    }

    @Test
    void scoreAfterUnlockTest() {
        parser.parse(map, "move north");
        parser.parse(map, "take key");
        parser.parse(map, "move south");
        parser.parse(map, "use key");

        // 100, less 2 moves, plus 10 for the unlock
        assertTrue(parser.parse(map, "score").contains("108"));
    }

    // quit and unknown commands

    @Test
    void runningTest() {
        assertTrue(map.isRunning());
    }

    @Test
    void quitTest() {
        parser.parse(map, "quit");

        assertFalse(map.isRunning());
    }

    @Test
    void exitTest() {
        parser.parse(map, "exit");

        assertFalse(map.isRunning());
    }

    @Test
    void unknownCommandTest() {
        assertNotNull(parser.parse(map, "dance"));
        assertEquals("hub", room());
        assertTrue(map.isRunning());
    }
}
