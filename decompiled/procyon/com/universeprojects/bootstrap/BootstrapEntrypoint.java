// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.bootstrap;

import java.io.File;
import java.util.ArrayList;
import org.bukkit.craftbukkit.Main;
import com.universeprojects.config.UniverseConfig;

public final class BootstrapEntrypoint
{
    private static final String DEFAULT_UNIVERSE_SETTINGS = "universespigot.yml";
    private static final String LONG_UNIVERSE_SETTINGS = "--universe-settings";
    private static final String SHORT_UNIVERSE_SETTINGS = "-universe-settings";
    
    private BootstrapEntrypoint() {
    }
    
    public static void main(final String[] array) throws Exception {
        final ResolvedLaunchArguments resolveUniverseSettingsFile = resolveUniverseSettingsFile(array);
        try {
            UniverseConfig.init(resolveUniverseSettingsFile.universeSettingsFile());
        }
        catch (final Throwable obj) {
            System.err.println("[bootstrap] Failed to initialize UniverseSpigot settings from " + String.valueOf(resolveUniverseSettingsFile.universeSettingsFile()) + ": " + String.valueOf(obj));
        }
        Main.main(resolveUniverseSettingsFile.forwardedArgs());
    }
    
    private static ResolvedLaunchArguments resolveUniverseSettingsFile(final String[] array) {
        final ArrayList list = new ArrayList(array.length);
        File universeSettingsFile = null;
        for (int i = 0; i < array.length; ++i) {
            final String anObject = array[i];
            if (anObject != null) {
                if (!anObject.isBlank()) {
                    if ("--universe-settings".equals(anObject) || "-universe-settings".equals(anObject) || "universe-settings".equals(anObject)) {
                        if (i + 1 < array.length) {
                            final String pathname = array[i + 1];
                            if (pathname != null && !pathname.isBlank()) {
                                universeSettingsFile = new File(pathname);
                                ++i;
                            }
                        }
                    }
                    else if (anObject.startsWith("--universe-settings=")) {
                        final String substring = anObject.substring("--universe-settings=".length());
                        if (!substring.isBlank()) {
                            universeSettingsFile = new File(substring);
                        }
                    }
                    else if (anObject.startsWith("-universe-settings=")) {
                        final String substring2 = anObject.substring("-universe-settings=".length());
                        if (!substring2.isBlank()) {
                            universeSettingsFile = new File(substring2);
                        }
                    }
                    else {
                        list.add(anObject);
                    }
                }
            }
        }
        if (universeSettingsFile == null) {
            universeSettingsFile = new File("universespigot.yml");
        }
        return new ResolvedLaunchArguments(universeSettingsFile, (String[])list.toArray(String[]::new));
    }
    
    record ResolvedLaunchArguments(File universeSettingsFile, String[] forwardedArgs) {}
}
