/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.subcommands;

import com.destroystokyo.paper.util.SneakyThrow;
import io.papermc.paper.command.PaperSubcommand;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEventSource;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public final class DumpListenersCommand
implements PaperSubcommand {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss");
    private static final String COMMAND_ARGUMENT_TO_FILE = "tofile";
    private static final MethodHandle EVENT_TYPES_HANDLE;
    private static transient /* synthetic */ String ZMCTtASvUO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public boolean execute(CommandSender sender, String subCommand, String[] args) {
        if (args.length >= 1 && args[0].equals(COMMAND_ARGUMENT_TO_FILE)) {
            this.dumpToFile(sender);
            return true;
        }
        this.doDumpListeners(sender, args);
        return true;
    }

    private void dumpToFile(CommandSender sender) {
        Path parent = Path.of("debug", new String[0]);
        Path path = parent.resolve("listeners-" + FORMATTER.format(LocalDateTime.now()) + ".txt");
        sender.sendMessage(((TextComponent)Component.text("Writing listeners into directory", (TextColor)NamedTextColor.GREEN).appendSpace()).append(((TextComponent)Component.text(parent.toString(), (TextColor)NamedTextColor.WHITE).hoverEvent((HoverEventSource)Component.text("Click to copy the full path of debug directory", (TextColor)NamedTextColor.WHITE))).clickEvent(ClickEvent.copyToClipboard(parent.toAbsolutePath().toString()))));
        try {
            Files.createDirectories(parent, new FileAttribute[0]);
            Files.createFile(path, new FileAttribute[0]);
            try (PrintWriter writer = new PrintWriter(path.toFile());){
                for (String eventClass : DumpListenersCommand.eventClassNames()) {
                    HandlerList handlers;
                    try {
                        handlers = (HandlerList)DumpListenersCommand.findClass(eventClass).getMethod("getHandlerList", new Class[0]).invoke(null, new Object[0]);
                    }
                    catch (ReflectiveOperationException e) {
                        continue;
                    }
                    if (handlers.getRegisteredListeners().length != 0) {
                        writer.println(eventClass);
                    }
                    for (RegisteredListener registeredListener : handlers.getRegisteredListeners()) {
                        writer.println(" - " + String.valueOf(registeredListener));
                    }
                }
            }
        }
        catch (IOException ex) {
            sender.sendMessage(Component.text("Failed to write dumped listener! See the console for more info.", (TextColor)NamedTextColor.RED));
            MinecraftServer.LOGGER.warn("Error occurred while dumping listeners", ex);
            return;
        }
        sender.sendMessage(((TextComponent)Component.text("Successfully written listeners into", (TextColor)NamedTextColor.GREEN).appendSpace()).append(((TextComponent)Component.text(path.toString(), (TextColor)NamedTextColor.WHITE).hoverEvent((HoverEventSource)Component.text("Click to copy the full path of the file", (TextColor)NamedTextColor.WHITE))).clickEvent(ClickEvent.copyToClipboard(path.toAbsolutePath().toString()))));
    }

    private void doDumpListeners(CommandSender sender, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(Component.text("Usage: /paper dumplisteners tofile|<className>", (TextColor)NamedTextColor.RED));
            return;
        }
        String className = args[0];
        try {
            HandlerList handlers = (HandlerList)DumpListenersCommand.findClass(className).getMethod("getHandlerList", new Class[0]).invoke(null, new Object[0]);
            if (handlers.getRegisteredListeners().length == 0) {
                sender.sendMessage(Component.text(className + " does not have any registered listeners."));
                return;
            }
            sender.sendMessage(Component.text("Listeners for " + className + ":"));
            for (RegisteredListener listener : handlers.getRegisteredListeners()) {
                Component hoverText = ((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("Priority: " + listener.getPriority().name() + " (" + listener.getPriority().getSlot() + ")", (TextColor)NamedTextColor.WHITE).append(Component.newline())).append(Component.text("Listener: " + String.valueOf(listener.getListener())))).append(Component.newline())).append(Component.text("Executor: " + String.valueOf(listener.getExecutor())))).append(Component.newline())).append(Component.text("Ignoring cancelled: " + listener.isIgnoringCancelled()));
                sender.sendMessage(((TextComponent)Component.text(listener.getPlugin().getName(), (TextColor)NamedTextColor.GREEN).append(Component.space())).append((Component)Component.text("(" + listener.getListener().getClass().getName() + ")", (TextColor)NamedTextColor.GRAY).hoverEvent((HoverEventSource)hoverText)));
            }
            sender.sendMessage(Component.text("Total listeners: " + handlers.getRegisteredListeners().length));
        }
        catch (ClassNotFoundException e) {
            sender.sendMessage(Component.text("Unable to find a class named '" + className + "'. Make sure to use the fully qualified name.", (TextColor)NamedTextColor.RED));
        }
        catch (NoSuchMethodException e) {
            sender.sendMessage(Component.text("Class '" + className + "' does not have a valid getHandlerList method.", (TextColor)NamedTextColor.RED));
        }
        catch (ReflectiveOperationException e) {
            sender.sendMessage(Component.text("Something went wrong, see the console for more details.", (TextColor)NamedTextColor.RED));
            MinecraftServer.LOGGER.warn("Error occurred while dumping listeners for class {}", (Object)className, (Object)e);
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String subCommand, String[] args) {
        return switch (args.length) {
            case 0 -> DumpListenersCommand.suggestions();
            case 1 -> DumpListenersCommand.suggestions().stream().filter(clazz -> clazz.toLowerCase(Locale.ROOT).contains(args[0].toLowerCase(Locale.ROOT))).toList();
            default -> Collections.emptyList();
        };
    }

    private static List<String> suggestions() {
        ArrayList<String> ret = new ArrayList<String>();
        ret.add(COMMAND_ARGUMENT_TO_FILE);
        ret.addAll(DumpListenersCommand.eventClassNames());
        return ret;
    }

    private static Set<String> eventClassNames() {
        try {
            return EVENT_TYPES_HANDLE.invokeExact();
        }
        catch (Throwable e) {
            SneakyThrow.sneaky(e);
            return Collections.emptySet();
        }
    }

    private static Class<?> findClass(String className) throws ClassNotFoundException {
        try {
            return Class.forName(className);
        }
        catch (ClassNotFoundException ignore) {
            for (Plugin plugin : Bukkit.getServer().getPluginManager().getPlugins()) {
                if (!plugin.isEnabled()) continue;
                try {
                    return Class.forName(className, false, plugin.getClass().getClassLoader());
                }
                catch (ClassNotFoundException classNotFoundException) {
                    // empty catch block
                }
            }
            throw new ClassNotFoundException(className);
        }
    }

    static {
        try {
            Field eventTypesField = HandlerList.class.getDeclaredField("EVENT_TYPES");
            eventTypesField.setAccessible(true);
            EVENT_TYPES_HANDLE = MethodHandles.lookup().unreflectGetter(eventTypesField);
        }
        catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}

