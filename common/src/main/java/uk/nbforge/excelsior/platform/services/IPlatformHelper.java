package uk.nbforge.excelsior.platform.services;

import java.util.Map;

public interface IPlatformHelper {
    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    Map<String, String> readModFolder(String modId, String folder);

    default String getEnvironmentName() {
        return isDevelopmentEnvironment() ? "development" : "production";
    }
}