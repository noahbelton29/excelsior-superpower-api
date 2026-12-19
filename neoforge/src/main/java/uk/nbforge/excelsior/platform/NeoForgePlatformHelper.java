package uk.nbforge.excelsior.platform;

import net.neoforged.fml.ModList;
import net.neoforged.fml.jarcontents.JarResource;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforgespi.language.IModFileInfo;
import uk.nbforge.excelsior.platform.services.IPlatformHelper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;

public class NeoForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.getCurrent().isProduction();
    }

    @Override
    public Map<String, String> readModFolder(String modId, String folder) {
        Map<String, String> files = new TreeMap<>();
        IModFileInfo mod = ModList.get().getModFileById(modId);
        if (mod == null) return files;

        String prefix = folder + "/";
        mod.getFile().getContents().visitContent(folder, (path, resource) -> {
            String name = path.substring(prefix.length());
            if (name.contains("/")) return;

            files.put(name, read(resource, path));
        });
        return files;
    }

    private static String read(JarResource resource, String path) {
        try {
            return new String(resource.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Couldn't read " + path, e);
        }
    }
}
