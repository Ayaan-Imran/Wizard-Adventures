package org.uob.a2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.uob.a2.gameobjects.GameMap;
import org.uob.a2.loader.MapFileException;
import org.uob.a2.loader.MapLoader;

// Helper for the tests: writes a layout and a content file into a folder so a
// game can be loaded from them.
public class MapFiles {

    public static MapLoader loader(Path folder, String layout, String content) throws IOException {
        Path layoutFile = folder.resolve("layout.txt");
        Path contentFile = folder.resolve("content.txt");
        Files.writeString(layoutFile, layout);
        Files.writeString(contentFile, content);
        return new MapLoader(layoutFile.toString(), contentFile.toString());
    }

    public static GameMap load(Path folder, String layout, String content) throws IOException, MapFileException {
        return loader(folder, layout, content).load();
    }
}
