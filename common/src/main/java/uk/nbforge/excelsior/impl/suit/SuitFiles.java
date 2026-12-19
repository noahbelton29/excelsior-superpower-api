package uk.nbforge.excelsior.impl.suit;

import uk.nbforge.excelsior.api.suit.SuitFile;
import uk.nbforge.excelsior.platform.Services;

import java.io.StringReader;
import java.util.Map;
import java.util.TreeMap;

public final class SuitFiles {
    private SuitFiles() {}

    public static Map<String, SuitFile> readAll(String modId) {
        Map<String, SuitFile> suits = new TreeMap<>();
        Map<String, String> files = Services.PLATFORM.readModFolder(modId, "assets/" + modId + "/suits");
        files.forEach((fileName, json) -> {
            if (!fileName.endsWith(".json")) return;

            String name = fileName.substring(0, fileName.length() - ".json".length());
            try {
                suits.put(name, SuitFile.parse(new StringReader(json)));
            } catch (RuntimeException e) {
                throw new IllegalStateException("Suit file " + modId + ":" + name + " is broken", e);
            }
        });
        return suits;
    }
}
