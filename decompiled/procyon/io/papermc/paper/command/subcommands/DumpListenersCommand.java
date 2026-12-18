// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.subcommands;

import java.lang.reflect.Field;
import java.lang.invoke.MethodHandles;
import org.bukkit.plugin.Plugin;
import org.bukkit.Bukkit;
import com.destroystokyo.paper.util.SneakyThrow;
import java.util.Set;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import java.util.List;
import org.bukkit.plugin.RegisteredListener;
import java.util.Iterator;
import java.io.IOException;
import net.minecraft.server.MinecraftServer;
import org.bukkit.event.HandlerList;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEventSource;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.Component;
import java.time.temporal.TemporalAccessor;
import java.time.LocalDateTime;
import java.nio.file.Path;
import org.bukkit.command.CommandSender;
import java.lang.invoke.MethodHandle;
import java.time.format.DateTimeFormatter;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.paper.command.PaperSubcommand;

@DefaultQualifier(NonNull.class)
public final class DumpListenersCommand implements PaperSubcommand
{
    private static final DateTimeFormatter FORMATTER;
    private static final String COMMAND_ARGUMENT_TO_FILE = "tofile";
    private static final MethodHandle EVENT_TYPES_HANDLE;
    
    @Override
    public boolean execute(final CommandSender sender, final String subCommand, final String[] args) {
        if (args.length >= 1 && args[0].equals("tofile")) {
            this.dumpToFile(sender);
            return true;
        }
        this.doDumpListeners(sender, args);
        return true;
    }
    
    private void dumpToFile(final CommandSender sender) {
        final Path parent = Path.of("debug", new String[0]);
        final Path path = parent.resolve("listeners-" + DumpListenersCommand.FORMATTER.format(LocalDateTime.now()) + ".txt");
        sender.sendMessage(Component.text("Writing listeners into directory", NamedTextColor.GREEN).appendSpace().append(Component.text(parent.toString(), NamedTextColor.WHITE).hoverEvent((HoverEventSource<?>)Component.text("Click to copy the full path of debug directory", NamedTextColor.WHITE)).clickEvent(ClickEvent.copyToClipboard(parent.toAbsolutePath().toString()))));
        try {
            Files.createDirectories(parent, (FileAttribute<?>[])new FileAttribute[0]);
            Files.createFile(path, (FileAttribute<?>[])new FileAttribute[0]);
            final PrintWriter writer = new PrintWriter(path.toFile());
            try {
                for (String eventClass : eventClassNames()) {
                    HandlerList handlers;
                    try {
                        handlers = (HandlerList)findClass(eventClass).getMethod("getHandlerList", (Class<?>[])new Class[0]).invoke(null, new Object[0]);
                    }
                    catch (final ReflectiveOperationException e) {
                        continue;
                    }
                    if (handlers.getRegisteredListeners().length != 0) {
                        writer.println(eventClass);
                    }
                    final RegisteredListener[] registeredListeners = handlers.getRegisteredListeners();
                    for (int length = registeredListeners.length, i = 0; i < length; ++i) {
                        final RegisteredListener registeredListener = registeredListeners[i];
                        writer.println(" - " + String.valueOf(registeredListener));
                    }
                }
                writer.close();
            }
            catch (final Throwable t) {
                try {
                    writer.close();
                }
                catch (final Throwable exception) {
                    t.addSuppressed(exception);
                }
                throw t;
            }
        }
        catch (final IOException ex) {
            sender.sendMessage(Component.text("Failed to write dumped listener! See the console for more info.", NamedTextColor.RED));
            MinecraftServer.LOGGER.warn("Error occurred while dumping listeners", ex);
            return;
        }
        sender.sendMessage(Component.text("Successfully written listeners into", NamedTextColor.GREEN).appendSpace().append(Component.text(path.toString(), NamedTextColor.WHITE).hoverEvent((HoverEventSource<?>)Component.text("Click to copy the full path of the file", NamedTextColor.WHITE)).clickEvent(ClickEvent.copyToClipboard(path.toAbsolutePath().toString()))));
    }
    
    private void doDumpListeners(final CommandSender sender, final String[] args) {
        if (args.length == 0) {
            sender.sendMessage(Component.text("Usage: /paper dumplisteners tofile|<className>", NamedTextColor.RED));
            return;
        }
        final String className = args[0];
        try {
            final HandlerList handlers = (HandlerList)findClass(className).getMethod("getHandlerList", (Class<?>[])new Class[0]).invoke(null, new Object[0]);
            if (handlers.getRegisteredListeners().length == 0) {
                sender.sendMessage(Component.text(className + " does not have any registered listeners."));
                return;
            }
            sender.sendMessage(Component.text("Listeners for " + className));
            final RegisteredListener[] registeredListeners = handlers.getRegisteredListeners();
            for (int length = registeredListeners.length, i = 0; i < length; ++i) {
                final RegisteredListener listener = registeredListeners[i];
                final Component hoverText = Component.text("Priority: " + listener.getPriority().name() + " (" + listener.getPriority().getSlot(), (TextColor)NamedTextColor.WHITE).append(Component.newline()).append(Component.text("Listener: " + String.valueOf(listener.getListener()))).append(Component.newline()).append(Component.text("Executor: " + String.valueOf(listener.getExecutor()))).append(Component.newline()).append(Component.text("Ignoring cancelled: " + listener.isIgnoringCancelled()));
                sender.sendMessage(Component.text(listener.getPlugin().getName(), NamedTextColor.GREEN).append(Component.space()).append(Component.text("(" + listener.getListener().getClass().getName(), (TextColor)NamedTextColor.GRAY).hoverEvent((HoverEventSource<?>)hoverText)));
            }
            sender.sendMessage(Component.text("Total listeners: " + handlers.getRegisteredListeners().length));
        }
        catch (final ClassNotFoundException e) {
            sender.sendMessage(Component.text("Unable to find a class named '" + className + "'. Make sure to use the fully qualified name.", (TextColor)NamedTextColor.RED));
        }
        catch (final NoSuchMethodException e2) {
            sender.sendMessage(Component.text("Class '" + className + "' does not have a valid getHandlerList method.", (TextColor)NamedTextColor.RED));
        }
        catch (final ReflectiveOperationException e3) {
            sender.sendMessage(Component.text("Something went wrong, see the console for more details.", NamedTextColor.RED));
            MinecraftServer.LOGGER.warn("Error occurred while dumping listeners for class {}", className, e3);
        }
    }
    
    @Override
    public List<String> tabComplete(final CommandSender sender, final String subCommand, final String[] args) {
        return switch (args.length) {
            case 0 -> suggestions();
            case 1 -> suggestions().stream().filter(clazz -> clazz.toLowerCase(Locale.ROOT).contains(args[0].toLowerCase(Locale.ROOT))).toList();
            default -> Collections.emptyList();
        };
    }
    
    private static List<String> suggestions() {
        final List<String> ret = new ArrayList<String>();
        ret.add("tofile");
        ret.addAll(eventClassNames());
        return ret;
    }
    
    private static Set<String> eventClassNames() {
        try {
            return DumpListenersCommand.EVENT_TYPES_HANDLE.invokeExact();
        }
        catch (final Throwable e) {
            SneakyThrow.sneaky(e);
            return Collections.emptySet();
        }
    }
    
    private static Class<?> findClass(final String className) throws ClassNotFoundException {
        try {
            return Class.forName(className);
        }
        catch (final ClassNotFoundException ignore) {
            for (final Plugin plugin : Bukkit.getServer().getPluginManager().getPlugins()) {
                if (plugin.isEnabled()) {
                    try {
                        return Class.forName(className, false, plugin.getClass().getClassLoader());
                    }
                    catch (final ClassNotFoundException ex) {}
                }
            }
            throw new ClassNotFoundException(className);
        }
    }
    
    static {
        FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss");
        try {
            final Field eventTypesField = HandlerList.class.getDeclaredField("EVENT_TYPES");
            eventTypesField.setAccessible(true);
            EVENT_TYPES_HANDLE = MethodHandles.lookup().unreflectGetter(eventTypesField);
        }
        catch (final ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
