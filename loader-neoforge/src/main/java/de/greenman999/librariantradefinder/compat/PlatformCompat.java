package de.greenman999.librariantradefinder.compat;

import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;

public final class PlatformCompat {
    private PlatformCompat() {
    }

    public static Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }
}
