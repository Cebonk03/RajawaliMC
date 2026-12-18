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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class DumpListenersCommand implements PaperSubcommand {
   private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss");
   private static final String COMMAND_ARGUMENT_TO_FILE = "tofile";
   private static final MethodHandle EVENT_TYPES_HANDLE;

   @Override
   public boolean execute(CommandSender sender, String subCommand, String[] args) {
      if (args.length >= 1 && args[0].equals("tofile")) {
         this.dumpToFile(sender);
         return true;
      } else {
         this.doDumpListeners(sender, args);
         return true;
      }
   }

   private void dumpToFile(CommandSender sender) {
      Path parent = Path.of("debug");
      Path path = parent.resolve("listeners-" + FORMATTER.format(LocalDateTime.now()) + ".txt");
      sender.sendMessage(
         ((TextComponent)Component.text("Writing listeners into directory", NamedTextColor.GREEN).appendSpace())
            .append(
               ((TextComponent)Component.text(parent.toString(), NamedTextColor.WHITE)
                     .hoverEvent(Component.text("Click to copy the full path of debug directory", NamedTextColor.WHITE)))
                  .clickEvent(ClickEvent.copyToClipboard(parent.toAbsolutePath().toString()))
            )
      );

      try {
         Files.createDirectories(parent);
         Files.createFile(path);

         try (PrintWriter writer = new PrintWriter(path.toFile())) {
            Iterator var5 = eventClassNames().iterator();

            label50:
            while (true) {
               String eventClass;
               HandlerList handlers;
               while (true) {
                  if (!var5.hasNext()) {
                     break label50;
                  }

                  eventClass = (String)var5.next();

                  try {
                     handlers = (HandlerList)findClass(eventClass).getMethod("getHandlerList").invoke(null);
                     break;
                  } catch (ReflectiveOperationException e) {
                  }
               }

               if (handlers.getRegisteredListeners().length != 0) {
                  writer.println(eventClass);
               }

               for (RegisteredListener registeredListener : handlers.getRegisteredListeners()) {
                  writer.println(" - " + registeredListener);
               }
            }
         }
      } catch (IOException ex) {
         sender.sendMessage(Component.text("Failed to write dumped listener! See the console for more info.", NamedTextColor.RED));
         MinecraftServer.LOGGER.warn("Error occurred while dumping listeners", ex);
         return;
      }

      sender.sendMessage(
         ((TextComponent)Component.text("Successfully written listeners into", NamedTextColor.GREEN).appendSpace())
            .append(
               ((TextComponent)Component.text(path.toString(), NamedTextColor.WHITE)
                     .hoverEvent(Component.text("Click to copy the full path of the file", NamedTextColor.WHITE)))
                  .clickEvent(ClickEvent.copyToClipboard(path.toAbsolutePath().toString()))
            )
      );
   }

   private void doDumpListeners(CommandSender sender, String[] args) {
      if (args.length == 0) {
         sender.sendMessage(Component.text("Usage: /paper dumplisteners tofile|<className>", NamedTextColor.RED));
      } else {
         String className = args[0];

         try {
            HandlerList handlers = (HandlerList)findClass(className).getMethod("getHandlerList").invoke(null);
            if (handlers.getRegisteredListeners().length == 0) {
               sender.sendMessage(Component.text(className + " does not have any registered listeners."));
               return;
            }

            sender.sendMessage(Component.text("Listeners for " + className + ":"));

            for (RegisteredListener listener : handlers.getRegisteredListeners()) {
               Component hoverText = ((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text(
                                    "Priority: " + listener.getPriority().name() + " (" + listener.getPriority().getSlot() + ")", NamedTextColor.WHITE
                                 )
                                 .append(Component.newline()))
                              .append(Component.text("Listener: " + listener.getListener())))
                           .append(Component.newline()))
                        .append(Component.text("Executor: " + listener.getExecutor())))
                     .append(Component.newline()))
                  .append(Component.text("Ignoring cancelled: " + listener.isIgnoringCancelled()));
               sender.sendMessage(
                  ((TextComponent)Component.text(listener.getPlugin().getName(), NamedTextColor.GREEN).append(Component.space()))
                     .append(Component.text("(" + listener.getListener().getClass().getName() + ")", NamedTextColor.GRAY).hoverEvent(hoverText))
               );
            }

            sender.sendMessage(Component.text("Total listeners: " + handlers.getRegisteredListeners().length));
         } catch (ClassNotFoundException e) {
            sender.sendMessage(
               Component.text("Unable to find a class named '" + className + "'. Make sure to use the fully qualified name.", NamedTextColor.RED)
            );
         } catch (NoSuchMethodException e) {
            sender.sendMessage(Component.text("Class '" + className + "' does not have a valid getHandlerList method.", NamedTextColor.RED));
         } catch (ReflectiveOperationException e) {
            sender.sendMessage(Component.text("Something went wrong, see the console for more details.", NamedTextColor.RED));
            MinecraftServer.LOGGER.warn("Error occurred while dumping listeners for class {}", className, e);
         }
      }
   }

   @Override
   public List<String> tabComplete(CommandSender sender, String subCommand, String[] args) {
      return switch (args.length) {
         case 0 -> suggestions();
         case 1 -> suggestions().stream().filter(clazz -> clazz.toLowerCase(Locale.ROOT).contains(args[0].toLowerCase(Locale.ROOT))).toList();
         default -> Collections.emptyList();
      };
   }

   private static List<String> suggestions() {
      List<String> ret = new ArrayList<>();
      ret.add("tofile");
      ret.addAll(eventClassNames());
      return ret;
   }

   private static Set<String> eventClassNames() {
      try {
         return (Set)EVENT_TYPES_HANDLE.invokeExact();
      } catch (Throwable e) {
         SneakyThrow.sneaky(e);
         return Collections.emptySet();
      }
   }

   private static Class<?> findClass(String className) throws ClassNotFoundException {
      try {
         return Class.forName(className);
      } catch (ClassNotFoundException ignore) {
         for (Plugin plugin : Bukkit.getServer().getPluginManager().getPlugins()) {
            if (plugin.isEnabled()) {
               try {
                  return Class.forName(className, false, plugin.getClass().getClassLoader());
               } catch (ClassNotFoundException var7) {
               }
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
      } catch (ReflectiveOperationException e) {
         throw new RuntimeException(e);
      }
   }
}
