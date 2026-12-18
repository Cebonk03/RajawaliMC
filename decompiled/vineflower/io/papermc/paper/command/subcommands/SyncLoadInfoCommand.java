package io.papermc.paper.command.subcommands;

import com.destroystokyo.paper.io.SyncLoadFinder;
import com.google.gson.JsonObject;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonWriter;
import io.papermc.paper.command.CommandUtil;
import io.papermc.paper.command.PaperSubcommand;
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.server.MinecraftServer;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class SyncLoadInfoCommand implements PaperSubcommand {
   private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss");

   @Override
   public boolean execute(CommandSender sender, String subCommand, String[] args) {
      this.doSyncLoadInfo(sender, args);
      return true;
   }

   @Override
   public List<String> tabComplete(CommandSender sender, String subCommand, String[] args) {
      return CommandUtil.getListMatchingLast(sender, args, "clear");
   }

   private void doSyncLoadInfo(CommandSender sender, String[] args) {
      if (!SyncLoadFinder.ENABLED) {
         String systemFlag = "-Dpaper.debug-sync-loads=true";
         sender.sendMessage(
            Component.text()
               .color(NamedTextColor.RED)
               .append(Component.text("This command requires the server startup flag '"))
               .append(
                  ((TextComponent)Component.text(systemFlag, NamedTextColor.WHITE).clickEvent(ClickEvent.copyToClipboard(systemFlag)))
                     .hoverEvent(HoverEvent.showText(Component.text("Click to copy the system flag")))
               )
               .append(Component.text("' to be set."))
         );
      } else if (args.length > 0 && args[0].equals("clear")) {
         SyncLoadFinder.clear();
         sender.sendMessage(Component.text("Sync load data cleared.", NamedTextColor.GRAY));
      } else {
         File file = new File(new File(new File("."), "debug"), "sync-load-info-" + FORMATTER.format(LocalDateTime.now()) + ".txt");
         file.getParentFile().mkdirs();
         sender.sendMessage(Component.text("Writing sync load info to " + file, NamedTextColor.GREEN));

         try {
            JsonObject data = SyncLoadFinder.serialize();
            StringWriter stringWriter = new StringWriter();
            JsonWriter jsonWriter = new JsonWriter(stringWriter);
            jsonWriter.setIndent(" ");
            jsonWriter.setLenient(false);
            Streams.write(data, jsonWriter);

            try (PrintStream out = new PrintStream(new FileOutputStream(file), false, StandardCharsets.UTF_8)) {
               out.print(stringWriter);
            }

            sender.sendMessage(Component.text("Successfully written sync load information!", NamedTextColor.GREEN));
         } catch (Throwable thr) {
            sender.sendMessage(Component.text("Failed to write sync load information! See the console for more info.", NamedTextColor.RED));
            MinecraftServer.LOGGER.warn("Error occurred while dumping sync chunk load info", thr);
         }
      }
   }
}
