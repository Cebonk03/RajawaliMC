/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.bootstrap;

import com.universeprojects.config.UniverseConfig;
import java.io.File;
import java.util.ArrayList;
import org.bukkit.craftbukkit.Main;

public final class BootstrapEntrypoint {
    private static final String DEFAULT_UNIVERSE_SETTINGS = "universespigot.yml";
    private static final String LONG_UNIVERSE_SETTINGS = "--universe-settings";
    private static final String SHORT_UNIVERSE_SETTINGS = "-universe-settings";
    private static transient /* synthetic */ String BaRbjdrkpL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BootstrapEntrypoint() {
    }

    public static void main(String[] stringArray) throws Exception {
        ResolvedLaunchArguments resolvedLaunchArguments = BootstrapEntrypoint.resolveUniverseSettingsFile(stringArray);
        try {
            UniverseConfig.init(resolvedLaunchArguments.universeSettingsFile());
        }
        catch (Throwable throwable) {
            System.err.println("[bootstrap] Failed to initialize UniverseSpigot settings from " + String.valueOf(resolvedLaunchArguments.universeSettingsFile()) + ": " + String.valueOf(throwable));
        }
        Main.main(resolvedLaunchArguments.forwardedArgs());
    }

    private static ResolvedLaunchArguments resolveUniverseSettingsFile(String[] stringArray) {
        ArrayList<String> arrayList = new ArrayList<String>(stringArray.length);
        File file = null;
        for (int i = 0; i < stringArray.length; ++i) {
            String string;
            String string2 = stringArray[i];
            if (string2 == null || string2.isBlank()) continue;
            if (LONG_UNIVERSE_SETTINGS.equals(string2) || SHORT_UNIVERSE_SETTINGS.equals(string2) || "universe-settings".equals(string2)) {
                if (i + 1 >= stringArray.length || (string = stringArray[i + 1]) == null || string.isBlank()) continue;
                file = new File(string);
                ++i;
                continue;
            }
            if (string2.startsWith("--universe-settings=")) {
                string = string2.substring("--universe-settings=".length());
                if (string.isBlank()) continue;
                file = new File(string);
                continue;
            }
            if (string2.startsWith("-universe-settings=")) {
                string = string2.substring("-universe-settings=".length());
                if (string.isBlank()) continue;
                file = new File(string);
                continue;
            }
            arrayList.add(string2);
        }
        if (file == null) {
            file = new File(DEFAULT_UNIVERSE_SETTINGS);
        }
        return new ResolvedLaunchArguments(file, (String[])arrayList.toArray(String[]::new));
    }

    private record ResolvedLaunchArguments(File universeSettingsFile, String[] forwardedArgs) {
        private static transient /* synthetic */ String UwgydRBVJr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

