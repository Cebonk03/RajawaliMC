package io.papermc.paper.adventure;

import com.google.common.collect.Collections2;
import java.util.Set;
import java.util.function.Function;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBar$Color;
import net.kyori.adventure.bossbar.BossBar$Listener;
import net.kyori.adventure.bossbar.BossBar$Overlay;
import net.kyori.adventure.bossbar.BossBarImplementation;
import net.kyori.adventure.bossbar.BossBarViewer;
import net.kyori.adventure.bossbar.BossBar.Flag;
import net.kyori.adventure.text.Component;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.jetbrains.annotations.NotNull;

public final class BossBarImplementationImpl implements BossBar$Listener, BossBarImplementation {
   private final BossBar bar;
   private ServerBossEvent vanilla;

   public BossBarImplementationImpl(BossBar bar) {
      this.bar = bar;
   }

   public void playerShow(CraftPlayer player) {
      if (this.vanilla == null) {
         this.vanilla = new ServerBossEvent(
            PaperAdventure.asVanilla(this.bar.name()), PaperAdventure.asVanilla(this.bar.color()), PaperAdventure.asVanilla(this.bar.overlay())
         );
         this.vanilla.adventure = this.bar;
         this.bar.addListener(this);
      }

      this.vanilla.addPlayer(player.getHandle());
   }

   public void playerHide(CraftPlayer player) {
      if (this.vanilla != null) {
         this.vanilla.removePlayer(player.getHandle());
         if (this.vanilla.getPlayers().isEmpty()) {
            this.bar.removeListener(this);
            this.vanilla = null;
         }
      }
   }

   @Override
   public void bossBarNameChanged(@NonNull BossBar bar, @NonNull Component oldName, @NonNull Component newName) {
      this.maybeBroadcast(ClientboundBossEventPacket::createUpdateNamePacket);
   }

   @Override
   public void bossBarProgressChanged(@NonNull BossBar bar, float oldProgress, float newProgress) {
      this.maybeBroadcast(ClientboundBossEventPacket::createUpdateProgressPacket);
   }

   @Override
   public void bossBarColorChanged(@NonNull BossBar bar, @NonNull BossBar.BossBar$Color oldColor, @NonNull BossBar.BossBar$Color newColor) {
      this.maybeBroadcast(ClientboundBossEventPacket::createUpdateStylePacket);
   }

   @Override
   public void bossBarOverlayChanged(@NonNull BossBar bar, @NonNull BossBar.BossBar$Overlay oldOverlay, @NonNull BossBar.BossBar$Overlay newOverlay) {
      this.maybeBroadcast(ClientboundBossEventPacket::createUpdateStylePacket);
   }

   @Override
   public void bossBarFlagsChanged(@NonNull BossBar bar, @NonNull Set<BossBar.BossBar> flagsAdded, @NonNull Set<BossBar.BossBar> flagsRemoved) {
      this.maybeBroadcast(ClientboundBossEventPacket::createUpdatePropertiesPacket);
   }

   @NotNull
   @Override
   public Iterable<? extends BossBarViewer> viewers() {
      return this.vanilla == null ? Set.of() : Collections2.transform(this.vanilla.getPlayers(), ServerPlayer::getBukkitEntity);
   }

   private void maybeBroadcast(Function<BossEvent, ClientboundBossEventPacket> fn) {
      if (this.vanilla != null) {
         this.vanilla.broadcast(fn);
      }
   }
}
