package io.papermc.paper.command.subcommands;

import io.papermc.paper.command.PaperSubcommand;
import io.papermc.paper.util.MCUtil;
import java.text.DecimalFormat;
import java.util.Iterator;
import java.util.LinkedHashSet;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class FixLightCommand implements PaperSubcommand {
   private static final ThreadLocal<DecimalFormat> ONE_DECIMAL_PLACES = ThreadLocal.withInitial(() -> new DecimalFormat("#,##0.0"));

   @Override
   public boolean execute(CommandSender sender, String subCommand, String[] args) {
      this.doFixLight(sender, args);
      return true;
   }

   private void doFixLight(CommandSender sender, String[] args) {
      if (!(sender instanceof Player)) {
         sender.sendMessage(Component.text("Only players can use this command", NamedTextColor.RED));
      } else {
         Runnable post = null;
         int radius = 2;
         if (args.length > 0) {
            try {
               int parsed = Integer.parseInt(args[0]);
               if (parsed < 0) {
                  sender.sendMessage(Component.text("Radius cannot be negative!", NamedTextColor.RED));
                  return;
               }

               int maxRadius = 32;
               radius = Math.min(32, parsed);
               if (radius != parsed) {
                  post = () -> sender.sendMessage(
                     Component.text(
                        "Radius '" + parsed + "' was not in the required range [0, 32], it was lowered to the maximum (32 chunks).", NamedTextColor.RED
                     )
                  );
               }
            } catch (Exception e) {
               sender.sendMessage(Component.text("'" + args[0] + "' is not a valid number.", NamedTextColor.RED));
               return;
            }
         }

         CraftPlayer player = (CraftPlayer)sender;
         ServerPlayer handle = player.getHandle();
         ServerLevel world = handle.level();
         ThreadedLevelLightEngine lightengine = world.getChunkSource().getLightEngine();
         this.starlightFixLight(handle, world, lightengine, radius, post);
      }
   }

   private void starlightFixLight(ServerPlayer sender, ServerLevel world, ThreadedLevelLightEngine lightengine, int radius, Runnable done) {
      long start = System.nanoTime();
      LinkedHashSet<ChunkPos> chunks = new LinkedHashSet<>(MCUtil.getSpiralOutChunks(sender.blockPosition(), radius));
      int[] pending = new int[1];
      Iterator<ChunkPos> iterator = chunks.iterator();

      while (iterator.hasNext()) {
         ChunkPos chunkPos = iterator.next();
         ChunkAccess chunk = (ChunkAccess)world.getChunkSource().getChunkForLighting(chunkPos.x, chunkPos.z);
         if (chunk != null && chunk.isLightCorrect() && chunk.getPersistedStatus().isOrAfter(ChunkStatus.LIGHT)) {
            pending[0]++;
         } else {
            iterator.remove();
         }
      }

      int[] relitChunks = new int[1];
      lightengine.starlight$serverRelightChunks(
         chunks,
         chunkPosx -> {
            relitChunks[0]++;
            sender.getBukkitEntity()
               .sendMessage(
                  Component.text()
                     .color(NamedTextColor.DARK_AQUA)
                     .append(
                        Component.text("Relit chunk ", NamedTextColor.BLUE),
                        Component.text(chunkPosx.toString()),
                        Component.text(", progress: ", NamedTextColor.BLUE),
                        Component.text(ONE_DECIMAL_PLACES.get().format(100.0 * relitChunks[0] / pending[0]) + "%")
                     )
               );
         },
         totalRelit -> {
            long end = System.nanoTime();
            sender.getBukkitEntity()
               .sendMessage(
                  Component.text()
                     .color(NamedTextColor.DARK_AQUA)
                     .append(
                        Component.text("Relit ", NamedTextColor.BLUE),
                        Component.text(totalRelit),
                        Component.text(" chunks. Took ", NamedTextColor.BLUE),
                        Component.text(ONE_DECIMAL_PLACES.get().format(1.0E-6 * (end - start)) + "ms")
                     )
               );
            if (done != null) {
               done.run();
            }
         }
      );
      sender.getBukkitEntity()
         .sendMessage(
            Component.text()
               .color(NamedTextColor.BLUE)
               .append(Component.text("Relighting "), Component.text(pending[0], NamedTextColor.DARK_AQUA), Component.text(" chunks"))
         );
   }
}
