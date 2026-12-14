package org.uob.a2.simulation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.uob.a2.MapFiles;
import org.uob.a2.gameobjects.EndCondition;
import org.uob.a2.gameobjects.GameMap;
import org.uob.a2.parser.Parser;

// The simulation, played through parser.parse. The content file says what each
// machine works with:
//   PRODUCER   ...;<resource made>;<amount>
//   CONSUMER   ...;<resource used>;<amount>
//   CONVERTER  ...;<resource used>;<amount>;<resource made>;<amount>
// The status command must show each resource as "name: amount".
class SimulationTest {

    @TempDir
    Path folder;

    private final Parser parser = new Parser();

    private final String oneRoom = """
        ROOM R0
        START R0
        """;

    private final String twoRooms = """
        ROOM R0
        ROOM R1
        START R0
        EXIT R0 NORTH R1
        EXIT R1 SOUTH R0
        """;

    // an end condition the test can switch on
    class Switch implements EndCondition {

        boolean met = false;

        public boolean isMet(GameMap map) {
            return met;
        }

        public String getMessage() {
            return "The game is over.";
        }
    }

    private String status(GameMap map) {
        return parser.parse(map, "status");
    }

    // ticks

    @Test
    void waitTest() throws Exception {
        GameMap map = MapFiles.load(folder, oneRoom, """
            ROOM;R0;hub;A central hub.
            MACHINE;R0;PRODUCER;pump;A hand pump.;ON;water;2
            """);

        assertNotNull(parser.parse(map, "wait"));
        assertTrue(status(map).contains("water: 2"));

        parser.parse(map, "wait");

        assertTrue(status(map).contains("water: 4"));
    }

    @Test
    void actionsTickTest() throws Exception {
        // the lab is north of the hub, and the vault is east of the lab but locked
        GameMap map = MapFiles.load(folder, """
            ROOM R0
            ROOM R1
            ROOM R2
            START R0
            EXIT R0 NORTH R1
            EXIT R1 SOUTH R0
            EXIT R1 EAST R2
            EXIT R2 WEST R1
            LOCKED R2 KEY_SLOT
            ITEM_SLOT R1 KEY_SLOT
            NPC_SLOT R1
            """, """
            ROOM;R0;hub;A central hub.
            ROOM;R1;lab;A small lab.
            ROOM;R2;vault;A locked vault.
            ITEM;KEY_SLOT;key;A small brass key.;The vault door clicks open.
            NPC;R1;guard;Halt!
            MACHINE;R0;PRODUCER;pump;A hand pump.;ON;water;2
            """);

        parser.parse(map, "move north");
        parser.parse(map, "take key");
        parser.parse(map, "use key");
        parser.parse(map, "talk guard");
        parser.parse(map, "wait");

        assertTrue(status(map).contains("water: 10"));
    }

    @Test
    void otherCommandsDoNotTickTest() throws Exception {
        GameMap map = MapFiles.load(folder, oneRoom, """
            ROOM;R0;hub;A central hub.
            MACHINE;R0;PRODUCER;pump;A hand pump.;ON;water;2
            """);

        parser.parse(map, "look");
        parser.parse(map, "inventory");
        parser.parse(map, "score");
        parser.parse(map, "status");
        parser.parse(map, "wait");

        assertTrue(status(map).contains("water: 2"));
    }

    @Test
    void machineInAnotherRoomTest() throws Exception {
        GameMap map = MapFiles.load(folder, twoRooms, """
            ROOM;R0;hub;A central hub.
            ROOM;R1;lab;A small lab.
            MACHINE;R1;PRODUCER;pump;A hand pump.;ON;water;2
            """);

        parser.parse(map, "wait");

        assertTrue(status(map).contains("water: 2"));
    }

    // machines

    @Test
    void lookShowsMachineTest() throws Exception {
        GameMap map = MapFiles.load(folder, oneRoom, """
            ROOM;R0;hub;A central hub.
            MACHINE;R0;PRODUCER;pump;A hand pump.;OFF;water;2
            """);

        assertTrue(parser.parse(map, "look").contains("pump"));
    }

    @Test
    void toggleTest() throws Exception {
        GameMap map = MapFiles.load(folder, oneRoom, """
            ROOM;R0;hub;A central hub.
            MACHINE;R0;PRODUCER;pump;A hand pump.;OFF;water;2
            RESOURCE;water;5
            """);

        // off, so nothing is made
        parser.parse(map, "wait");
        assertTrue(status(map).contains("water: 5"));

        // switching it on is an action, and the tick comes after the action
        parser.parse(map, "toggle pump");
        assertTrue(status(map).contains("water: 7"));

        parser.parse(map, "toggle pump");
        parser.parse(map, "wait");
        assertTrue(status(map).contains("water: 7"));
    }

    @Test
    void toggleMachineInAnotherRoomTest() throws Exception {
        GameMap map = MapFiles.load(folder, twoRooms, """
            ROOM;R0;hub;A central hub.
            ROOM;R1;lab;A small lab.
            MACHINE;R1;PRODUCER;pump;A hand pump.;OFF;water;2
            RESOURCE;water;5
            """);

        // the pump is in the lab, so it cannot be switched on from the hub
        assertNotNull(parser.parse(map, "toggle pump"));
        parser.parse(map, "wait");
        assertTrue(status(map).contains("water: 5"));

        parser.parse(map, "move north");
        parser.parse(map, "toggle pump");
        assertTrue(status(map).contains("water: 7"));
    }

    @Test
    void toggleUnknownMachineTest() throws Exception {
        GameMap map = MapFiles.load(folder, oneRoom, "ROOM;R0;hub;A central hub.\n");

        assertNotNull(parser.parse(map, "toggle toaster"));
    }

    @Test
    void consumerTest() throws Exception {
        GameMap map = MapFiles.load(folder, oneRoom, """
            ROOM;R0;hub;A central hub.
            MACHINE;R0;CONSUMER;drain;A floor drain.;ON;water;1
            RESOURCE;water;3
            """);

        parser.parse(map, "wait");

        assertTrue(status(map).contains("water: 2"));
    }

    @Test
    void consumerWithoutResourceTest() throws Exception {
        GameMap map = MapFiles.load(folder, oneRoom, """
            ROOM;R0;hub;A central hub.
            MACHINE;R0;CONSUMER;drain;A floor drain.;ON;water;1
            """);

        assertNotNull(parser.parse(map, "wait"));
        assertTrue(map.isRunning());
    }

    @Test
    void converterTest() throws Exception {
        GameMap map = MapFiles.load(folder, oneRoom, """
            ROOM;R0;hub;A central hub.
            MACHINE;R0;CONVERTER;boiler;A boiler.;ON;water;1;steam;2
            RESOURCE;water;3
            """);

        parser.parse(map, "wait");

        assertTrue(status(map).contains("water: 2"));
        assertTrue(status(map).contains("steam: 2"));
    }

    @Test
    void converterWithoutEnoughInputTest() throws Exception {
        // it needs 2 water but there is only 1, so it uses none and makes nothing
        GameMap map = MapFiles.load(folder, oneRoom, """
            ROOM;R0;hub;A central hub.
            MACHINE;R0;CONVERTER;boiler;A boiler.;ON;water;2;steam;2
            RESOURCE;water;1
            """);

        assertNotNull(parser.parse(map, "wait"));
        assertTrue(status(map).contains("water: 1"));
        assertFalse(status(map).contains("steam: 2"));
    }

    @Test
    void tickOrderTest() throws Exception {
        // listed in reverse, but producers must still run first, then
        // converters, then consumers
        GameMap map = MapFiles.load(folder, oneRoom, """
            ROOM;R0;hub;A central hub.
            MACHINE;R0;CONSUMER;turbine;A turbine.;ON;steam;1
            MACHINE;R0;CONVERTER;boiler;A boiler.;ON;water;1;steam;2
            MACHINE;R0;PRODUCER;pump;A hand pump.;ON;water;2
            """);

        parser.parse(map, "wait");

        assertTrue(status(map).contains("water: 1"));
        assertTrue(status(map).contains("steam: 1"));
    }

    // ending the game

    @Test
    void noEndConditionTest() throws Exception {
        GameMap map = MapFiles.load(folder, oneRoom, "ROOM;R0;hub;A central hub.\n");

        parser.parse(map, "wait");
        parser.parse(map, "wait");

        assertTrue(map.isRunning());
    }

    @Test
    void endConditionNotMetTest() throws Exception {
        GameMap map = MapFiles.load(folder, oneRoom, "ROOM;R0;hub;A central hub.\n");
        map.addEndCondition(new Switch());

        parser.parse(map, "wait");

        assertTrue(map.isRunning());
    }

    @Test
    void endConditionMetTest() throws Exception {
        GameMap map = MapFiles.load(folder, oneRoom, "ROOM;R0;hub;A central hub.\n");
        Switch condition = new Switch();
        map.addEndCondition(condition);
        parser.parse(map, "wait");

        condition.met = true;
        String result = parser.parse(map, "wait");

        assertTrue(result.contains("The game is over."));
        assertFalse(map.isRunning());
    }
}
