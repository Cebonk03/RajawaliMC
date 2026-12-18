// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.subcommands;

import java.nio.file.Path;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.command.Command;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import java.time.temporal.TemporalAccessor;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.nio.file.Paths;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.paper.command.PaperSubcommand;

@DefaultQualifier(NonNull.class)
public final class HeapDumpCommand implements PaperSubcommand
{
    @Override
    public boolean execute(final CommandSender sender, final String subCommand, final String[] args) {
        this.dumpHeap(sender);
        return true;
    }
    
    private void dumpHeap(final CommandSender sender) {
        final Path dir = Paths.get("./dumps", new String[0]);
        final String name = "heap-dump-" + DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss").format(LocalDateTime.now());
        Command.broadcastCommandMessage(sender, Component.text("Writing JVM heap data...", NamedTextColor.YELLOW));
        final Path file = CraftServer.dumpHeap(dir, name);
        if (file != null) {
            Command.broadcastCommandMessage(sender, Component.text("Heap dump saved to " + String.valueOf(file), (TextColor)NamedTextColor.GREEN));
        }
        else {
            Command.broadcastCommandMessage(sender, Component.text("Failed to write heap dump, see server log for details", NamedTextColor.RED));
        }
    }
}
