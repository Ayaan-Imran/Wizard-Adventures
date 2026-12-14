package org.uob.a2;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.uob.a2.gameobjects.EndCondition;
import org.uob.a2.gameobjects.GameObject;
import org.uob.a2.gameobjects.Item;
import org.uob.a2.gameobjects.Key;
import org.uob.a2.gameobjects.Machine;
import org.uob.a2.gameobjects.Npc;
import org.uob.a2.gameobjects.Room;
import org.uob.a2.loader.MapFileException;
import org.uob.a2.simulation.Consumer;
import org.uob.a2.simulation.Producer;
import org.uob.a2.simulation.Tickable;

// Checks how the classes are related to each other, not what they do.
// A.class.isAssignableFrom(B.class) is true when B extends or implements A.
class StructureTest {

    @TempDir
    Path folder;

    // loads a one-room map holding the given machine and returns that machine
    private Machine machine(String name, String machineLine) throws Exception {
        Room room = MapFiles.load(
            folder,
            "ROOM R0\nSTART R0\n",
            "ROOM;R0;hub;A central hub.\n" + machineLine + "\n"
        ).getCurrentRoom();
        return room.getMachine(name);
    }

    @Test
    void gameObjectTest() {
        assertTrue(Modifier.isAbstract(GameObject.class.getModifiers()));
        assertTrue(GameObject.class.isAssignableFrom(Room.class));
        assertTrue(GameObject.class.isAssignableFrom(Item.class));
        assertTrue(GameObject.class.isAssignableFrom(Npc.class));
        assertTrue(GameObject.class.isAssignableFrom(Machine.class));
    }

    @Test
    void keyTest() {
        assertTrue(Item.class.isAssignableFrom(Key.class));
    }

    @Test
    void machineTest() {
        assertTrue(Modifier.isAbstract(Machine.class.getModifiers()));
        assertTrue(Tickable.class.isAssignableFrom(Machine.class));
    }

    @Test
    void producerTest() throws Exception {
        Machine pump = machine("pump", "MACHINE;R0;PRODUCER;pump;A hand pump.;ON;water;2");

        assertNotNull(pump);
        assertTrue(pump instanceof Producer);
        assertFalse(pump instanceof Consumer);
    }

    @Test
    void consumerTest() throws Exception {
        Machine drain = machine("drain", "MACHINE;R0;CONSUMER;drain;A floor drain.;ON;water;1");

        assertNotNull(drain);
        assertTrue(drain instanceof Consumer);
        assertFalse(drain instanceof Producer);
    }

    @Test
    void converterTest() throws Exception {
        Machine boiler = machine("boiler", "MACHINE;R0;CONVERTER;boiler;A boiler.;ON;water;1;steam;2");

        assertNotNull(boiler);
        assertTrue(boiler instanceof Producer);
        assertTrue(boiler instanceof Consumer);
    }

    @Test
    void interfacesTest() {
        assertTrue(Tickable.class.isInterface());
        assertTrue(Producer.class.isInterface());
        assertTrue(Consumer.class.isInterface());
        assertTrue(EndCondition.class.isInterface());
    }

    @Test
    void mapFileExceptionTest() {
        assertTrue(Exception.class.isAssignableFrom(MapFileException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(MapFileException.class));
    }
}
