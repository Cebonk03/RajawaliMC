package org.bukkit.craftbukkit;

import io.papermc.paper.util.Holderable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import org.bukkit.NamespacedKey;

public class CraftGameEvent extends org.bukkit.GameEvent implements Holderable<GameEvent> {
   private final Holder<GameEvent> holder;

   public static org.bukkit.GameEvent minecraftHolderToBukkit(Holder<GameEvent> minecraft) {
      return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.GAME_EVENT);
   }

   public static Holder<GameEvent> bukkitToMinecraftHolder(org.bukkit.GameEvent bukkit) {
      return CraftRegistry.bukkitToMinecraftHolder(bukkit);
   }

   public CraftGameEvent(Holder<GameEvent> holder) {
      this.holder = holder;
   }

   @Override
   public Holder<GameEvent> getHolder() {
      return this.holder;
   }

   @Override
   public int getRange() {
      return this.getHandle().notificationRadius();
   }

   @Override
   public int getVibrationLevel() {
      return VibrationSystem.getGameEventFrequency(this.getHolder().unwrapKey().orElseThrow());
   }

   @Override
   public NamespacedKey getKey() {
      return Holderable.super.getKey();
   }

   @Override
   public boolean equals(Object other) {
      return Holderable.super.implEquals(other);
   }

   @Override
   public int hashCode() {
      return Holderable.super.implHashCode();
   }

   @Override
   public String toString() {
      return Holderable.super.implToString();
   }
}
