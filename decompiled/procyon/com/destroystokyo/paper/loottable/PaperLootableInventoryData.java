// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.loottable;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.UUIDUtil;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import java.util.Objects;
import net.minecraft.world.level.Level;
import io.papermc.paper.configuration.type.DurationOrDisabled;
import io.papermc.paper.configuration.type.Duration;
import java.util.concurrent.TimeUnit;
import java.util.Iterator;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.HashMap;
import net.minecraft.world.level.storage.ValueInput;
import io.papermc.paper.configuration.WorldConfiguration;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.RandomizableContainer;
import java.util.UUID;
import java.util.Map;
import java.util.Random;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public class PaperLootableInventoryData
{
    private static final Random RANDOM;
    private long lastFill;
    private long nextRefill;
    private int numRefills;
    private Map<UUID, Long> lootedPlayers;
    public static final LootTableInterface<RandomizableContainer> CONTAINER;
    public static final LootTableInterface<ContainerEntity> ENTITY;
    private static final String ROOT = "Paper.LootableData";
    private static final String LAST_FILL = "lastFill";
    private static final String NEXT_REFILL = "nextRefill";
    private static final String NUM_REFILLS = "numRefills";
    private static final String LOOTED_PLAYERS = "lootedPlayers";
    
    public PaperLootableInventoryData() {
        this.lastFill = -1L;
        this.nextRefill = -1L;
        this.numRefills = 0;
    }
    
    public long getLastFill() {
        return this.lastFill;
    }
    
    long getNextRefill() {
        return this.nextRefill;
    }
    
    long setNextRefill(final long nextRefill) {
        final long prev = this.nextRefill;
        this.nextRefill = nextRefill;
        return prev;
    }
    
    public <T> boolean shouldReplenish(final T lootTableHolder, final LootTableInterface<T> holderInterface, final Player player) {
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
        final WorldConfiguration paperConfig = holderInterface.paperConfig(lootTableHolder);
        if (paperConfig.lootables.maxRefills != -1 && this.numRefills >= paperConfig.lootables.maxRefills) {
            return false;
        }
        if (this.nextRefill > System.currentTimeMillis()) {
            return false;
        }
        final org.bukkit.entity.Player bukkitPlayer = (org.bukkit.entity.Player)player.getBukkitEntity();
        final LootableInventoryReplenishEvent event = new LootableInventoryReplenishEvent(bukkitPlayer, holderInterface.getInventoryForEvent(lootTableHolder));
        event.setCancelled(!this.canPlayerLoot(player.getUUID(), paperConfig));
        return event.callEvent();
    }
    
    public <T> boolean shouldClearLootTable(final T lootTableHolder, final LootTableInterface<T> holderInterface, final Player player) {
        this.lastFill = System.currentTimeMillis();
        final WorldConfiguration paperConfig = holderInterface.paperConfig(lootTableHolder);
        if (paperConfig.lootables.autoReplenish) {
            final long min = paperConfig.lootables.refreshMin.seconds();
            final long max = paperConfig.lootables.refreshMax.seconds();
            this.nextRefill = this.lastFill + (min + PaperLootableInventoryData.RANDOM.nextLong(max - min + 1L)) * 1000L;
            ++this.numRefills;
            if (paperConfig.lootables.resetSeedOnFill) {
                holderInterface.setSeed(lootTableHolder, 0L);
            }
            if (player != null) {
                this.setPlayerLootedState(player.getUUID(), true);
            }
            return false;
        }
        return true;
    }
    
    public void loadNbt(final ValueInput input) {
        final ValueInput data = input.childOrEmpty("Paper.LootableData");
        this.lastFill = data.getLongOr("lastFill", -1L);
        this.nextRefill = data.getLongOr("nextRefill", -1L);
        this.numRefills = data.getIntOr("numRefills", 0);
        final ValueInput.TypedInputList<SerializedLootedPlayerEntry> list = data.listOrEmpty("lootedPlayers", SerializedLootedPlayerEntry.CODEC);
        if (!list.isEmpty()) {
            this.lootedPlayers = new HashMap<UUID, Long>();
            list.forEach(serializedLootedPlayerEntry -> this.lootedPlayers.put(serializedLootedPlayerEntry.uuid, serializedLootedPlayerEntry.time));
        }
    }
    
    public void saveNbt(final ValueOutput output) {
        final ValueOutput data = output.child("Paper.LootableData");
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
            final ValueOutput.TypedOutputList<SerializedLootedPlayerEntry> list = data.list("lootedPlayers", SerializedLootedPlayerEntry.CODEC);
            for (final Map.Entry<UUID, Long> entry : this.lootedPlayers.entrySet()) {
                list.add(new SerializedLootedPlayerEntry(entry.getKey(), entry.getValue()));
            }
        }
        if (data.isEmpty()) {
            output.discard("Paper.LootableData");
        }
    }
    
    void setPlayerLootedState(final UUID player, final boolean looted) {
        if (looted && this.lootedPlayers == null) {
            this.lootedPlayers = new HashMap<UUID, Long>();
        }
        if (looted) {
            this.lootedPlayers.put(player, System.currentTimeMillis());
        }
        else if (this.lootedPlayers != null) {
            this.lootedPlayers.remove(player);
        }
    }
    
    boolean canPlayerLoot(final UUID player, final WorldConfiguration worldConfiguration) {
        final Long lastLooted = this.getLastLooted(player);
        if (!worldConfiguration.lootables.restrictPlayerReloot || lastLooted == null) {
            return true;
        }
        final DurationOrDisabled restrictPlayerRelootTime = worldConfiguration.lootables.restrictPlayerRelootTime;
        return !restrictPlayerRelootTime.value().isEmpty() && TimeUnit.SECONDS.toMillis(restrictPlayerRelootTime.value().get().seconds()) + lastLooted < System.currentTimeMillis();
    }
    
    boolean hasPlayerLooted(final UUID player) {
        return this.lootedPlayers != null && this.lootedPlayers.containsKey(player);
    }
    
    Long getLastLooted(final UUID player) {
        return (this.lootedPlayers != null) ? this.lootedPlayers.get(player) : null;
    }
    
    static {
        RANDOM = new Random();
        CONTAINER = new LootTableInterface<RandomizableContainer>() {
            @Override
            public WorldConfiguration paperConfig(final RandomizableContainer holder) {
                return Objects.requireNonNull(holder.getLevel(), "Can only manager loot replenishment on block entities in a world").paperConfig();
            }
            
            @Override
            public void setSeed(final RandomizableContainer holder, final long seed) {
                holder.setLootTableSeed(seed);
            }
            
            @Override
            public boolean hasLootTable(final RandomizableContainer holder) {
                return holder.getLootTable() != null;
            }
            
            @Override
            public LootableInventory getInventoryForEvent(final RandomizableContainer holder) {
                return holder.getLootableInventory();
            }
        };
        ENTITY = new LootTableInterface<ContainerEntity>() {
            @Override
            public WorldConfiguration paperConfig(final ContainerEntity holder) {
                return holder.level().paperConfig();
            }
            
            @Override
            public void setSeed(final ContainerEntity holder, final long seed) {
                holder.setContainerLootTableSeed(seed);
            }
            
            @Override
            public boolean hasLootTable(final ContainerEntity holder) {
                return holder.getContainerLootTable() != null;
            }
            
            @Override
            public LootableInventory getInventoryForEvent(final ContainerEntity holder) {
                return holder.getLootableInventory();
            }
        };
    }
    
    record SerializedLootedPlayerEntry(UUID uuid, long time) {
        public static final Codec<SerializedLootedPlayerEntry> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(UUIDUtil.CODEC.fieldOf("UUID").forGetter(SerializedLootedPlayerEntry::uuid), Codec.LONG.optionalFieldOf("Time", 0L).forGetter(SerializedLootedPlayerEntry::time)).apply(instance, SerializedLootedPlayerEntry::new));
        }
    }
    
    public interface LootTableInterface<T>
    {
        WorldConfiguration paperConfig(final T p0);
        
        void setSeed(final T p0, final long p1);
        
        boolean hasLootTable(final T p0);
        
        LootableInventory getInventoryForEvent(final T p0);
    }
}
