package de.greenman999.librariantradefinder.compat;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

public final class PlatformCompat {
    private PlatformCompat() {
    }

    public static Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }
}
