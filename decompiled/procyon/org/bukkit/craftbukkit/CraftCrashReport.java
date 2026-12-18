// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import java.util.Iterator;
import org.bukkit.plugin.PluginDescriptionFile;
import java.io.Writer;
import java.io.PrintWriter;
import org.bukkit.Chunk;
import java.util.Collection;
import org.bukkit.plugin.Plugin;
import org.bukkit.World;
import java.util.Map;
import java.util.Arrays;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import java.io.StringWriter;
import io.papermc.paper.ServerBuildInfo;
import java.util.function.Supplier;

public class CraftCrashReport implements Supplier<String>
{
    @Override
    public String get() {
        final ServerBuildInfo build = ServerBuildInfo.buildInfo();
        final StringWriter value = new StringWriter();
        try {
            value.append("\n   BrandInfo: ").append(String.format("%s (%s) version %s", build.brandName(), build.brandId(), build.asString(ServerBuildInfo.StringRepresentation.VERSION_FULL)));
            value.append("\n   Running: ").append(Bukkit.getName()).append(" version ").append(Bukkit.getVersion()).append(" (Implementing API version ").append(Bukkit.getBukkitVersion()).append(") ").append(String.valueOf(MinecraftServer.getServer().usesAuthentication()));
            value.append("\n   Plugins: {");
            for (final Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
                final PluginDescriptionFile description = plugin.getDescription();
                final boolean legacy = CraftMagicNumbers.isLegacy(description);
                value.append(' ').append(description.getFullName()).append(legacy ? "*" : "").append(' ').append(description.getMain()).append(' ').append(Arrays.toString(description.getAuthors().toArray())).append(',');
            }
            value.append("}\n   Warnings: ").append(Bukkit.getWarningState().name());
            value.append("\n   Reload Count: ").append(String.valueOf(MinecraftServer.getServer().server.reloadCount));
            value.append("\n   Threads: {");
            for (final Map.Entry<Thread, ? extends Object[]> entry : Thread.getAllStackTraces().entrySet()) {
                value.append(' ').append(entry.getKey().getState().name()).append(' ').append(entry.getKey().getName()).append(": ").append(Arrays.toString((Object[])(Object)entry.getValue())).append(',');
            }
            value.append("}\n   ").append(Bukkit.getScheduler().toString());
            value.append("\n   Force Loaded Chunks: {");
            for (final World world : Bukkit.getWorlds()) {
                value.append(' ').append(world.getName()).append(": {");
                for (final Map.Entry<Plugin, Collection<Chunk>> entry2 : world.getPluginChunkTickets().entrySet()) {
                    value.append(' ').append(entry2.getKey().getDescription().getFullName()).append(": ").append(Integer.toString(entry2.getValue().size())).append(',');
                }
                value.append("},");
            }
            value.append("}");
        }
        catch (final Throwable t) {
            value.append("\n   Failed to handle CraftCrashReport:\n");
            final PrintWriter writer = new PrintWriter(value);
            t.printStackTrace(writer);
            writer.flush();
        }
        return value.toString();
    }
}
