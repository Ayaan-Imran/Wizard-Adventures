package org.uob.a2.loader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.uob.a2.MapFiles;
import org.uob.a2.gameobjects.GameMap;
import org.uob.a2.parser.Parser;

// Loading a game from a layout file and a content file.
class MapLoaderTest {

    @TempDir
    Path folder;

    private final Parser parser = new Parser();

    // the vault is east of the hub and locked by the item in KEY_SLOT
    private final String layout = """
        # lines starting with # are comments
        ROOM R0
        ROOM R1

        START R0
        EXIT R0 EAST R1
        EXIT R1 WEST R0
        LOCKED R1 KEY_SLOT
        ITEM_SLOT R0 KEY_SLOT
        ITEM_SLOT R0
        NPC_SLOT R1
        """;

    private final String content = """
        # lines starting with # are comments
        ROOM;R0;hub;A central hub.
        ROOM;R1;vault;A locked vault.

        ITEM;KEY_SLOT;key;A small brass key.;The vault door clicks open.
        ITEM;R0;scanner;A handheld scanner.;It beeps.
        NPC;R1;guard;Halt!
        MACHINE;R0;PRODUCER;pump;A hand pump.;ON;water;2
        MACHINE;R1;CONSUMER;drain;A floor drain.;OFF;water;1
        RESOURCE;water;5
        """;

    private void assertBadFile(String layout, String content) throws IOException {
        MapLoader loader = MapFiles.loader(folder, layout, content);

        assertThrows(MapFileException.class, () -> loader.load());
    }

    // a good pair of files

    @Test
    void startRoomTest() throws Exception {
        GameMap map = MapFiles.load(folder, layout, content);

        assertEquals("hub", map.getCurrentRoom().getName());
        assertTrue(map.isRunning());
        assertTrue(parser.parse(map, "look").contains("A central hub."));
    }

    @Test
    void exitDirectionTest() throws Exception {
        GameMap map = MapFiles.load(folder, layout, content);
        String result = parser.parse(map, "look");

        assertTrue(result.contains("east"));
    }

    @Test
    void lockedRoomTest() throws Exception {
        GameMap map = MapFiles.load(folder, layout, content);

        parser.parse(map, "move east");

        assertEquals("hub", map.getCurrentRoom().getName());
    }

    @Test
    void keyTest() throws Exception {
        GameMap map = MapFiles.load(folder, layout, content);

        parser.parse(map, "take key");
        parser.parse(map, "use key");
        parser.parse(map, "move east");

        assertEquals("vault", map.getCurrentRoom().getName());
    }

    @Test
    void exitBackTest() throws Exception {
        GameMap map = MapFiles.load(folder, layout, content);
        parser.parse(map, "take key");
        parser.parse(map, "use key");
        parser.parse(map, "move east");

        parser.parse(map, "move west");

        assertEquals("hub", map.getCurrentRoom().getName());
    }

    @Test
    void keyUnlocksEveryEntranceTest() throws Exception {
        // the vault can be entered from the hub and from the annex
        GameMap map = MapFiles.load(folder, """
            ROOM R0
            ROOM R1
            ROOM R2
            START R0
            EXIT R0 EAST R2
            EXIT R0 NORTH R1
            EXIT R1 SOUTH R0
            EXIT R1 EAST R2
            LOCKED R2 KEY_SLOT
            ITEM_SLOT R0 KEY_SLOT
            """, """
            ROOM;R0;hub;A central hub.
            ROOM;R1;annex;A side room.
            ROOM;R2;vault;A locked vault.
            ITEM;KEY_SLOT;key;A small brass key.;The vault door clicks open.
            """);

        parser.parse(map, "move north");
        parser.parse(map, "move east");
        assertEquals("annex", map.getCurrentRoom().getName());

        parser.parse(map, "move south");
        parser.parse(map, "take key");
        parser.parse(map, "use key");
        parser.parse(map, "move north");
        parser.parse(map, "move east");

        assertEquals("vault", map.getCurrentRoom().getName());
    }

    @Test
    void itemsTest() throws Exception {
        GameMap map = MapFiles.load(folder, layout, content);
        String result = parser.parse(map, "look");

        assertTrue(result.contains("key"));
        assertTrue(result.contains("scanner"));
        assertTrue(parser.parse(map, "look key").contains("A small brass key."));
        assertTrue(parser.parse(map, "look scanner").contains("A handheld scanner."));
    }

    @Test
    void npcTest() throws Exception {
        GameMap map = MapFiles.load(folder, layout, content);
        parser.parse(map, "take key");
        parser.parse(map, "use key");
        parser.parse(map, "move east");

        assertTrue(parser.parse(map, "talk guard").contains("Halt!"));
    }

    @Test
    void resourceTest() throws Exception {
        GameMap map = MapFiles.load(folder, layout, content);

        assertTrue(parser.parse(map, "status").contains("water: 5"));
    }

    @Test
    void machinesTest() throws Exception {
        GameMap map = MapFiles.load(folder, layout, content);

        parser.parse(map, "wait");
        String result = parser.parse(map, "status");

        // the pump is ON and the drain is OFF, so 2 water is added to the 5
        assertTrue(result.contains("water: 7"));
    }

    // files that cannot be loaded

    @Test
    void missingFileTest() {
        MapLoader loader = new MapLoader(
            folder.resolve("missing.txt").toString(),
            folder.resolve("missing.txt").toString()
        );

        assertThrows(IOException.class, () -> loader.load());
    }

    @Test
    void noStartRoomTest() throws Exception {
        assertBadFile("ROOM R0\n", "ROOM;R0;hub;A central hub.\n");
    }

    @Test
    void unknownLayoutEntryTest() throws Exception {
        assertBadFile("ROOM R0\nSTART R0\nDOOR R0\n", "ROOM;R0;hub;A central hub.\n");
    }

    @Test
    void exitToUnknownRoomTest() throws Exception {
        assertBadFile("ROOM R0\nSTART R0\nEXIT R0 EAST R9\n", "ROOM;R0;hub;A central hub.\n");
    }

    @Test
    void unknownContentEntryTest() throws Exception {
        assertBadFile(layout, "ROOM;R0;hub;A central hub.\nMONSTER;R0;troll\n");
    }

    @Test
    void unknownMachineTypeTest() throws Exception {
        assertBadFile(layout, "ROOM;R0;hub;A central hub.\nMACHINE;R0;TOASTER;toaster;A toaster.;ON;bread;1\n");
    }
}
