package com.destroystokyo.paper.loottable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.papermc.paper.configuration.WorldConfiguration;
import io.papermc.paper.configuration.type.DurationOrDisabled;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public class PaperLootableInventoryData {
   private static final Random RANDOM = new Random();
   private long lastFill = -1L;
   private long nextRefill = -1L;
   private int numRefills = 0;
   private @Nullable Map<UUID, Long> lootedPlayers;
   public static final PaperLootableInventoryData.LootTableInterface<RandomizableContainer> CONTAINER = new PaperLootableInventoryData.LootTableInterface<RandomizableContainer>() {
      public WorldConfiguration paperConfig(RandomizableContainer holder) {
         return Objects.requireNonNull(holder.getLevel(), "Can only manager loot replenishment on block entities in a world").paperConfig();
      }

      public void setSeed(RandomizableContainer holder, long seed) {
         holder.setLootTableSeed(seed);
      }

      public boolean hasLootTable(RandomizableContainer holder) {
         return holder.getLootTable() != null;
      }

      public LootableInventory getInventoryForEvent(RandomizableContainer holder) {
         return holder.getLootableInventory();
      }
   };
   public static final PaperLootableInventoryData.LootTableInterface<ContainerEntity> ENTITY = new PaperLootableInventoryData.LootTableInterface<ContainerEntity>() {
      public WorldConfiguration paperConfig(ContainerEntity holder) {
         return holder.level().paperConfig();
      }

      public void setSeed(ContainerEntity holder, long seed) {
         holder.setContainerLootTableSeed(seed);
      }

      public boolean hasLootTable(ContainerEntity holder) {
         return holder.getContainerLootTable() != null;
      }

      public LootableInventory getInventoryForEvent(ContainerEntity holder) {
         return holder.getLootableInventory();
      }
   };
   private static final String ROOT = "Paper.LootableData";
   private static final String LAST_FILL = "lastFill";
   private static final String NEXT_REFILL = "nextRefill";
   private static final String NUM_REFILLS = "numRefills";
   private static final String LOOTED_PLAYERS = "lootedPlayers";

   public long getLastFill() {
      return this.lastFill;
   }

   long getNextRefill() {
      return this.nextRefill;
   }

   long setNextRefill(long nextRefill) {
      long prev = this.nextRefill;
      this.nextRefill = nextRefill;
      return prev;
   }

   public <T> boolean shouldReplenish(T lootTableHolder, PaperLootableInventoryData.LootTableInterface<T> holderInterface, @Nullable Player player) {
      if (!holderInterface.hasLootTable(lootTableHolder)) {
         return false;
      }

      if (this.lastFill == -1L || !holderInterface.paperConfig(lootTableHolder).lootables.autoReplenish) {
         return true;
      }

      if (player == null) {
         return false;
      }

      if (this.nextRefill == -1L) {
         return false;
      }

      WorldConfiguration paperConfig = holderInterface.paperConfig(lootTableHolder);
      if (paperConfig.lootables.maxRefills != -1 && this.numRefills >= paperConfig.lootables.maxRefills) {
         return false;
      }

      if (this.nextRefill > System.currentTimeMillis()) {
         return false;
      }

      org.bukkit.entity.Player bukkitPlayer = (org.bukkit.entity.Player)player.getBukkitEntity();
      LootableInventoryReplenishEvent event = new LootableInventoryReplenishEvent(bukkitPlayer, holderInterface.getInventoryForEvent(lootTableHolder));
      event.setCancelled(!this.canPlayerLoot(player.getUUID(), paperConfig));
      return event.callEvent();
   }

   public <T> boolean shouldClearLootTable(T lootTableHolder, PaperLootableInventoryData.LootTableInterface<T> holderInterface, @Nullable Player player) {
      this.lastFill = System.currentTimeMillis();
      WorldConfiguration paperConfig = holderInterface.paperConfig(lootTableHolder);
      if (paperConfig.lootables.autoReplenish) {
         long min = paperConfig.lootables.refreshMin.seconds();
         long max = paperConfig.lootables.refreshMax.seconds();
         this.nextRefill = this.lastFill + (min + RANDOM.nextLong(max - min + 1L)) * 1000L;
         this.numRefills++;
         if (paperConfig.lootables.resetSeedOnFill) {
            holderInterface.setSeed(lootTableHolder, 0L);
         }

         if (player != null) {
            this.setPlayerLootedState(player.getUUID(), true);
         }

         return false;
      } else {
         return true;
      }
   }

   public void loadNbt(ValueInput input) {
      ValueInput data = input.childOrEmpty("Paper.LootableData");
      this.lastFill = data.getLongOr("lastFill", -1L);
      this.nextRefill = data.getLongOr("nextRefill", -1L);
      this.numRefills = data.getIntOr("numRefills", 0);
      ValueInput.TypedInputList<PaperLootableInventoryData.SerializedLootedPlayerEntry> list = data.listOrEmpty(
         "lootedPlayers", PaperLootableInventoryData.SerializedLootedPlayerEntry.CODEC
      );
      if (!list.isEmpty()) {
         this.lootedPlayers = new HashMap<>();
         list.forEach(serializedLootedPlayerEntry -> this.lootedPlayers.put(serializedLootedPlayerEntry.uuid, serializedLootedPlayerEntry.time));
      }
   }

   public void saveNbt(ValueOutput output) {
      ValueOutput data = output.child("Paper.LootableData");
      if (this.nextRefill != -1L) {
         data.putLong("nextRefill", this.nextRefill);
      }

      if (this.lastFill != -1L) {
         data.putLong("lastFill", this.lastFill);
      }

      if (this.numRefills != 0) {
         data.putInt("numRefills", this.numRefills);
      }

      if (this.lootedPlayers != null && !this.lootedPlayers.isEmpty()) {
         ValueOutput.TypedOutputList<PaperLootableInventoryData.SerializedLootedPlayerEntry> list = data.list(
            "lootedPlayers", PaperLootableInventoryData.SerializedLootedPlayerEntry.CODEC
         );

         for (Entry<UUID, Long> entry : this.lootedPlayers.entrySet()) {
            list.add(new PaperLootableInventoryData.SerializedLootedPlayerEntry(entry.getKey(), entry.getValue()));
         }
      }

      if (data.isEmpty()) {
         output.discard("Paper.LootableData");
      }
   }

   void setPlayerLootedState(UUID player, boolean looted) {
      if (looted && this.lootedPlayers == null) {
         this.lootedPlayers = new HashMap<>();
      }

      if (looted) {
         this.lootedPlayers.put(player, System.currentTimeMillis());
      } else if (this.lootedPlayers != null) {
         this.lootedPlayers.remove(player);
      }
   }

   boolean canPlayerLoot(UUID player, WorldConfiguration worldConfiguration) {
      Long lastLooted = this.getLastLooted(player);
      if (worldConfiguration.lootables.restrictPlayerReloot && lastLooted != null) {
         DurationOrDisabled restrictPlayerRelootTime = worldConfiguration.lootables.restrictPlayerRelootTime;
         return restrictPlayerRelootTime.value().isEmpty()
            ? false
            : TimeUnit.SECONDS.toMillis(restrictPlayerRelootTime.value().get().seconds()) + lastLooted < System.currentTimeMillis();
      } else {
         return true;
      }
   }

   boolean hasPlayerLooted(UUID player) {
      return this.lootedPlayers != null && this.lootedPlayers.containsKey(player);
   }

   @Nullable Long getLastLooted(UUID player) {
      return this.lootedPlayers != null ? this.lootedPlayers.get(player) : null;
   }

   public interface LootTableInterface<T> {
      WorldConfiguration paperConfig(T var1);

      void setSeed(T var1, long var2);

      boolean hasLootTable(T var1);

      LootableInventory getInventoryForEvent(T var1);
   }

   record SerializedLootedPlayerEntry(UUID uuid, long time) {
      public static final Codec<PaperLootableInventoryData.SerializedLootedPlayerEntry> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               UUIDUtil.CODEC.fieldOf("UUID").forGetter(PaperLootableInventoryData.SerializedLootedPlayerEntry::uuid),
               Codec.LONG.optionalFieldOf("Time", 0L).forGetter(PaperLootableInventoryData.SerializedLootedPlayerEntry::time)
            )
            .apply(instance, PaperLootableInventoryData.SerializedLootedPlayerEntry::new)
      );
   }
}
