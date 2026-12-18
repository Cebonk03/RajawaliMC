// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import java.util.stream.Stream;
import org.jetbrains.annotations.Nullable;
import java.util.function.Predicate;
import java.util.Objects;
import io.papermc.paper.plugin.provider.classloader.ConfiguredPluginClassLoader;
import java.util.Optional;
import org.bukkit.plugin.java.JavaPlugin;

public class StackWalkerUtil
{
    @Nullable
    public static JavaPlugin getFirstPluginCaller() {
        final Optional<JavaPlugin> foundFrame = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).walk(stream -> stream.map(frame -> {
            final ClassLoader classLoader = frame.getDeclaringClass().getClassLoader();
            JavaPlugin plugin;
            if (classLoader instanceof final ConfiguredPluginClassLoader configuredPluginClassLoader) {
                plugin = configuredPluginClassLoader.getPlugin();
            }
            else {
                plugin = null;
            }
            return plugin;
        }).filter(Objects::nonNull).findFirst());
        return foundFrame.orElse(null);
    }
}
