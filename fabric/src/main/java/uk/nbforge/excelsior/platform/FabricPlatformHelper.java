package uk.nbforge.excelsior.platform;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import uk.nbforge.excelsior.platform.services.IPlatformHelper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Stream;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public Map<String, String> readModFolder(String modId, String folder) {
        Map<String, String> files = new TreeMap<>();
        Optional<ModContainer> mod = FabricLoader.getInstance().getModContainer(modId);
        if (mod.isEmpty()) return files;

        for (Path root : mod.get().getRootPaths()) {
            readFolder(root.resolve(folder), files);
        }
        return files;
    }

    private static void readFolder(Path folder, Map<String, String> files) {
        if (!Files.isDirectory(folder)) return;

        try (Stream<Path> paths = Files.list(folder)) {
            List<Path> regularFiles = paths.filter(Files::isRegularFile).toList();
            for (Path file : regularFiles) {
                files.put(file.getFileName().toString(), Files.readString(file));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Couldn't read " + folder, e);
        }
    }
}
