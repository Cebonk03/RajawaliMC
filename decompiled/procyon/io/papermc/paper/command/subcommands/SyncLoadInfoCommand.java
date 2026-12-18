// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.subcommands;

import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.ComponentBuilder;
import com.google.gson.JsonObject;
import net.minecraft.server.MinecraftServer;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.io.FileOutputStream;
import com.google.gson.JsonElement;
import com.google.gson.internal.Streams;
import java.io.Writer;
import com.google.gson.stream.JsonWriter;
import java.io.StringWriter;
import java.time.temporal.TemporalAccessor;
import java.time.LocalDateTime;
import java.io.File;
import net.kyori.adventure.text.event.HoverEventSource;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import com.destroystokyo.paper.io.SyncLoadFinder;
import io.papermc.paper.command.CommandUtil;
import java.util.List;
import org.bukkit.command.CommandSender;
import java.time.format.DateTimeFormatter;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.paper.command.PaperSubcommand;

@DefaultQualifier(NonNull.class)
public final class SyncLoadInfoCommand implements PaperSubcommand
{
    private static final DateTimeFormatter FORMATTER;
    
    @Override
    public boolean execute(final CommandSender sender, final String subCommand, final String[] args) {
        this.doSyncLoadInfo(sender, args);
        return true;
    }
    
    @Override
    public List<String> tabComplete(final CommandSender sender, final String subCommand, final String[] args) {
        return CommandUtil.getListMatchingLast(sender, args, "clear");
    }
    
    private void doSyncLoadInfo(final CommandSender sender, final String[] args) {
        if (!SyncLoadFinder.ENABLED) {
            final String systemFlag = "-Dpaper.debug-sync-loads=true";
            sender.sendMessage(((ComponentBuilder<C, ComponentLike>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.RED)).append(Component.text("This command requires the server startup flag '"))).append(Component.text(systemFlag, NamedTextColor.WHITE).clickEvent(ClickEvent.copyToClipboard(systemFlag)).hoverEvent((HoverEventSource<?>)HoverEvent.showText(Component.text("Click to copy the system flag"))))).append(Component.text("' to be set.")));
            return;
        }
        if (args.length > 0 && args[0].equals("clear")) {
            SyncLoadFinder.clear();
            sender.sendMessage(Component.text("Sync load data cleared.", NamedTextColor.GRAY));
            return;
        }
        final File file = new File(new File(new File("."), "debug"), "sync-load-info-" + SyncLoadInfoCommand.FORMATTER.format(LocalDateTime.now()) + ".txt");
        file.getParentFile().mkdirs();
        sender.sendMessage(Component.text("Writing sync load info to " + String.valueOf(file), (TextColor)NamedTextColor.GREEN));
        try {
            final JsonObject data = SyncLoadFinder.serialize();
            final StringWriter stringWriter = new StringWriter();
            final JsonWriter jsonWriter = new JsonWriter(stringWriter);
            jsonWriter.setIndent(" ");
            jsonWriter.setLenient(false);
            Streams.write(data, jsonWriter);
            try (final PrintStream out = new PrintStream(new FileOutputStream(file), false, StandardCharsets.UTF_8)) {
                out.print(stringWriter);
            }
            sender.sendMessage(Component.text("Successfully written sync load information!", NamedTextColor.GREEN));
        }
        catch (final Throwable thr) {
            sender.sendMessage(Component.text("Failed to write sync load information! See the console for more info.", NamedTextColor.RED));
            MinecraftServer.LOGGER.warn("Error occurred while dumping sync chunk load info", thr);
        }
    }
    
    static {
        FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss");
    }
}
