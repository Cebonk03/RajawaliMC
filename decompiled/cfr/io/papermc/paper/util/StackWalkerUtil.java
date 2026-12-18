/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.util;

import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

public class StackWalkerUtil {
    private static transient /* synthetic */ String wNBaJmoPmH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Nullable
    public static JavaPlugin getFirstPluginCaller() {
        Optional foundFrame = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).walk(stream -> stream.map(frame -> {
            JavaPlugin plugin;
            ClassLoader classLoader = frame.getDeclaringClass().getClassLoader();
            if (classLoader instanceof ConfiguredPluginClassLoader) {
                ConfiguredPluginClassLoader configuredPluginClassLoader = (ConfiguredPluginClassLoader)((Object)classLoader);
                plugin = configuredPluginClassLoader.getPlugin();
            } else {
                plugin = null;
            }
            return plugin;
        }).filter(Objects::nonNull).findFirst());
        return foundFrame.orElse(null);
    }
}

