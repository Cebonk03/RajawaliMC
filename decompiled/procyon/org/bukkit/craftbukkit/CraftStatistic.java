// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import com.google.common.collect.ImmutableBiMap;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import org.bukkit.Material;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import org.bukkit.entity.EntityType;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import org.bukkit.inventory.ItemType;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.block.BlockType;
import net.minecraft.stats.Stats;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.stats.Stat;
import com.google.common.base.Preconditions;
import com.google.common.collect.BiMap;
import org.bukkit.Statistic;
import net.minecraft.resources.Identifier;

public enum CraftStatistic
{
    ANIMALS_BRED(Stats.ANIMALS_BRED), 
    AVIATE_ONE_CM(Stats.AVIATE_ONE_CM), 
    BELL_RING(Stats.BELL_RING), 
    BOAT_ONE_CM(Stats.BOAT_ONE_CM), 
    ARMOR_CLEANED(Stats.CLEAN_ARMOR), 
    BANNER_CLEANED(Stats.CLEAN_BANNER), 
    CLEAN_SHULKER_BOX(Stats.CLEAN_SHULKER_BOX), 
    CLIMB_ONE_CM(Stats.CLIMB_ONE_CM), 
    CROUCH_ONE_CM(Stats.CROUCH_ONE_CM), 
    DAMAGE_ABSORBED(Stats.DAMAGE_ABSORBED), 
    DAMAGE_BLOCKED_BY_SHIELD(Stats.DAMAGE_BLOCKED_BY_SHIELD), 
    DAMAGE_DEALT(Stats.DAMAGE_DEALT), 
    DAMAGE_DEALT_ABSORBED(Stats.DAMAGE_DEALT_ABSORBED), 
    DAMAGE_DEALT_RESISTED(Stats.DAMAGE_DEALT_RESISTED), 
    DAMAGE_RESISTED(Stats.DAMAGE_RESISTED), 
    DAMAGE_TAKEN(Stats.DAMAGE_TAKEN), 
    DEATHS(Stats.DEATHS), 
    DROP_COUNT(Stats.DROP), 
    CAKE_SLICES_EATEN(Stats.EAT_CAKE_SLICE), 
    ITEM_ENCHANTED(Stats.ENCHANT_ITEM), 
    FALL_ONE_CM(Stats.FALL_ONE_CM), 
    CAULDRON_FILLED(Stats.FILL_CAULDRON), 
    FISH_CAUGHT(Stats.FISH_CAUGHT), 
    FLY_ONE_CM(Stats.FLY_ONE_CM), 
    HAPPY_GHAST_ONE_CM(Stats.HAPPY_GHAST_ONE_CM), 
    HORSE_ONE_CM(Stats.HORSE_ONE_CM), 
    DISPENSER_INSPECTED(Stats.INSPECT_DISPENSER), 
    DROPPER_INSPECTED(Stats.INSPECT_DROPPER), 
    HOPPER_INSPECTED(Stats.INSPECT_HOPPER), 
    INTERACT_WITH_ANVIL(Stats.INTERACT_WITH_ANVIL), 
    BEACON_INTERACTION(Stats.INTERACT_WITH_BEACON), 
    INTERACT_WITH_BLAST_FURNACE(Stats.INTERACT_WITH_BLAST_FURNACE), 
    BREWINGSTAND_INTERACTION(Stats.INTERACT_WITH_BREWINGSTAND), 
    INTERACT_WITH_CAMPFIRE(Stats.INTERACT_WITH_CAMPFIRE), 
    INTERACT_WITH_CARTOGRAPHY_TABLE(Stats.INTERACT_WITH_CARTOGRAPHY_TABLE), 
    CRAFTING_TABLE_INTERACTION(Stats.INTERACT_WITH_CRAFTING_TABLE), 
    FURNACE_INTERACTION(Stats.INTERACT_WITH_FURNACE), 
    INTERACT_WITH_GRINDSTONE(Stats.INTERACT_WITH_GRINDSTONE), 
    INTERACT_WITH_LECTERN(Stats.INTERACT_WITH_LECTERN), 
    INTERACT_WITH_LOOM(Stats.INTERACT_WITH_LOOM), 
    INTERACT_WITH_SMITHING_TABLE(Stats.INTERACT_WITH_SMITHING_TABLE), 
    INTERACT_WITH_SMOKER(Stats.INTERACT_WITH_SMOKER), 
    INTERACT_WITH_STONECUTTER(Stats.INTERACT_WITH_STONECUTTER), 
    JUMP(Stats.JUMP), 
    LEAVE_GAME(Stats.LEAVE_GAME), 
    MINECART_ONE_CM(Stats.MINECART_ONE_CM), 
    MOB_KILLS(Stats.MOB_KILLS), 
    NAUTILUS_ONE_CM(Stats.NAUTILUS_ONE_CM), 
    OPEN_BARREL(Stats.OPEN_BARREL), 
    CHEST_OPENED(Stats.OPEN_CHEST), 
    ENDERCHEST_OPENED(Stats.OPEN_ENDERCHEST), 
    SHULKER_BOX_OPENED(Stats.OPEN_SHULKER_BOX), 
    PIG_ONE_CM(Stats.PIG_ONE_CM), 
    NOTEBLOCK_PLAYED(Stats.PLAY_NOTEBLOCK), 
    RECORD_PLAYED(Stats.PLAY_RECORD), 
    PLAY_ONE_MINUTE(Stats.PLAY_TIME), 
    PLAYER_KILLS(Stats.PLAYER_KILLS), 
    FLOWER_POTTED(Stats.POT_FLOWER), 
    RAID_TRIGGER(Stats.RAID_TRIGGER), 
    RAID_WIN(Stats.RAID_WIN), 
    SLEEP_IN_BED(Stats.SLEEP_IN_BED), 
    SNEAK_TIME(Stats.CROUCH_TIME), 
    SPRINT_ONE_CM(Stats.SPRINT_ONE_CM), 
    STRIDER_ONE_CM(Stats.STRIDER_ONE_CM), 
    SWIM_ONE_CM(Stats.SWIM_ONE_CM), 
    TALKED_TO_VILLAGER(Stats.TALKED_TO_VILLAGER), 
    TARGET_HIT(Stats.TARGET_HIT), 
    TIME_SINCE_DEATH(Stats.TIME_SINCE_DEATH), 
    TIME_SINCE_REST(Stats.TIME_SINCE_REST), 
    TOTAL_WORLD_TIME(Stats.TOTAL_WORLD_TIME), 
    TRADED_WITH_VILLAGER(Stats.TRADED_WITH_VILLAGER), 
    TRAPPED_CHEST_TRIGGERED(Stats.TRIGGER_TRAPPED_CHEST), 
    NOTEBLOCK_TUNED(Stats.TUNE_NOTEBLOCK), 
    CAULDRON_USED(Stats.USE_CAULDRON), 
    WALK_ON_WATER_ONE_CM(Stats.WALK_ON_WATER_ONE_CM), 
    WALK_ONE_CM(Stats.WALK_ONE_CM), 
    WALK_UNDER_WATER_ONE_CM(Stats.WALK_UNDER_WATER_ONE_CM), 
    BREAK_ITEM(Identifier.withDefaultNamespace("broken")), 
    CRAFT_ITEM(Identifier.withDefaultNamespace("crafted")), 
    DROP(Identifier.withDefaultNamespace("dropped")), 
    KILL_ENTITY(Identifier.withDefaultNamespace("killed")), 
    ENTITY_KILLED_BY(Identifier.withDefaultNamespace("killed_by")), 
    MINE_BLOCK(Identifier.withDefaultNamespace("mined")), 
    PICKUP(Identifier.withDefaultNamespace("picked_up")), 
    USE_ITEM(Identifier.withDefaultNamespace("used"));
    
    private final Identifier minecraftKey;
    private final Statistic bukkit;
    private static final BiMap<Identifier, Statistic> statistics;
    
    private CraftStatistic(final Identifier minecraftKey) {
        this.minecraftKey = minecraftKey;
        this.bukkit = Statistic.valueOf(this.name());
        Preconditions.checkState(this.bukkit != null, "Bukkit statistic %s does not exist", this.name());
    }
    
    public static Statistic getBukkitStatistic(final Stat<?> statistic) {
        Preconditions.checkArgument(statistic != null, (Object)"NMS Statistic cannot be null");
        final Registry statRegistry = statistic.getType().getRegistry();
        Identifier nmsKey = BuiltInRegistries.STAT_TYPE.getKey(statistic.getType());
        if (statRegistry == BuiltInRegistries.CUSTOM_STAT) {
            nmsKey = (Identifier)statistic.getValue();
        }
        return CraftStatistic.statistics.get(nmsKey);
    }
    
    public static Stat getNMSStatistic(final Statistic bukkit) {
        Preconditions.checkArgument(bukkit.getType() == Statistic.Type.UNTYPED, (Object)"This method only accepts untyped statistics");
        final Stat<Identifier> nms = Stats.CUSTOM.get(CraftStatistic.statistics.inverse().get(bukkit));
        Preconditions.checkArgument(nms != null, "NMS Statistic %s does not exist", bukkit);
        return nms;
    }
    
    private static Stat getBlockTypeStatistic(final Statistic stat, final BlockType blockType) {
        Preconditions.checkArgument(blockType != null, (Object)"BlockType cannot be null");
        try {
            if (stat == Statistic.MINE_BLOCK) {
                return Stats.BLOCK_MINED.get(CraftBlockType.bukkitToMinecraftNew(blockType));
            }
        }
        catch (final ArrayIndexOutOfBoundsException e) {
            return null;
        }
        return null;
    }
    
    private static Stat getItemTypeStatistic(final Statistic stat, final ItemType itemType) {
        Preconditions.checkArgument(itemType != null, (Object)"ItemType cannot be null");
        try {
            if (stat == Statistic.CRAFT_ITEM) {
                return Stats.ITEM_CRAFTED.get(CraftItemType.bukkitToMinecraftNew(itemType));
            }
            if (stat == Statistic.USE_ITEM) {
                return Stats.ITEM_USED.get(CraftItemType.bukkitToMinecraftNew(itemType));
            }
            if (stat == Statistic.BREAK_ITEM) {
                return Stats.ITEM_BROKEN.get(CraftItemType.bukkitToMinecraftNew(itemType));
            }
            if (stat == Statistic.PICKUP) {
                return Stats.ITEM_PICKED_UP.get(CraftItemType.bukkitToMinecraftNew(itemType));
            }
            if (stat == Statistic.DROP) {
                return Stats.ITEM_DROPPED.get(CraftItemType.bukkitToMinecraftNew(itemType));
            }
        }
        catch (final ArrayIndexOutOfBoundsException e) {
            return null;
        }
        return null;
    }
    
    public static Stat getEntityStatistic(final Statistic stat, final EntityType entity) {
        Preconditions.checkArgument(entity != null, (Object)"EntityType cannot be null");
        if (entity.getName() != null) {
            final net.minecraft.world.entity.EntityType<?> nmsEntity = CraftEntityType.bukkitToMinecraft(entity);
            if (stat == Statistic.KILL_ENTITY) {
                return Stats.ENTITY_KILLED.get(nmsEntity);
            }
            if (stat == Statistic.ENTITY_KILLED_BY) {
                return Stats.ENTITY_KILLED_BY.get(nmsEntity);
            }
        }
        return null;
    }
    
    public static EntityType getEntityTypeFromStatistic(final Stat<net.minecraft.world.entity.EntityType<?>> statistic) {
        Preconditions.checkArgument(statistic != null, (Object)"NMS Statistic cannot be null");
        return CraftEntityType.minecraftToBukkit(statistic.getValue());
    }
    
    public static Material getMaterialFromStatistic(final Stat<?> statistic) {
        final Object value = statistic.getValue();
        if (value instanceof final Item statisticItemValue) {
            return CraftItemType.minecraftToBukkit(statisticItemValue);
        }
        final Object value2 = statistic.getValue();
        if (value2 instanceof final Block statisticBlockValue) {
            return CraftBlockType.minecraftToBukkit(statisticBlockValue);
        }
        return null;
    }
    
    public static void incrementStatistic(final ServerStatsCounter manager, final Statistic statistic, final ServerPlayer player) {
        incrementStatistic(manager, statistic, 1, player);
    }
    
    public static void decrementStatistic(final ServerStatsCounter manager, final Statistic statistic, final ServerPlayer player) {
        decrementStatistic(manager, statistic, 1, player);
    }
    
    public static int getStatistic(final ServerStatsCounter manager, final Statistic statistic) {
        Preconditions.checkArgument(statistic != null, (Object)"Statistic cannot be null");
        Preconditions.checkArgument(statistic.getType() == Statistic.Type.UNTYPED, (Object)"Must supply additional parameter for this statistic");
        return manager.getValue(getNMSStatistic(statistic));
    }
    
    public static void incrementStatistic(final ServerStatsCounter manager, final Statistic statistic, final int amount, final ServerPlayer player) {
        Preconditions.checkArgument(amount > 0, (Object)"Amount must be greater than 0");
        setStatistic(manager, statistic, getStatistic(manager, statistic) + amount, player);
    }
    
    public static void decrementStatistic(final ServerStatsCounter manager, final Statistic statistic, final int amount, final ServerPlayer player) {
        Preconditions.checkArgument(amount > 0, (Object)"Amount must be greater than 0");
        setStatistic(manager, statistic, getStatistic(manager, statistic) - amount, player);
    }
    
    public static void setStatistic(final ServerStatsCounter manager, final Statistic statistic, final int newValue, final ServerPlayer player) {
        Preconditions.checkArgument(statistic != null, (Object)"Statistic cannot be null");
        Preconditions.checkArgument(statistic.getType() == Statistic.Type.UNTYPED, (Object)"Must supply additional parameter for this statistic");
        Preconditions.checkArgument(newValue >= 0, (Object)"Value must be greater than or equal to 0");
        final Stat nmsStatistic = getNMSStatistic(statistic);
        manager.setValue(null, nmsStatistic, newValue);
        if (player != null) {
            player.level().getCraftServer().getScoreboardManager().forAllObjectives(nmsStatistic, player, score -> score.set(newValue));
        }
    }
    
    public static void incrementStatistic(final ServerStatsCounter manager, final Statistic statistic, final Material material, final ServerPlayer player) {
        incrementStatistic(manager, statistic, material, 1, player);
    }
    
    public static void decrementStatistic(final ServerStatsCounter manager, final Statistic statistic, final Material material, final ServerPlayer player) {
        decrementStatistic(manager, statistic, material, 1, player);
    }
    
    public static int getStatistic(final ServerStatsCounter manager, final Statistic statistic, final Material material) {
        Preconditions.checkArgument(statistic != null, (Object)"Statistic cannot be null");
        Preconditions.checkArgument(material != null, (Object)"Material cannot be null");
        Stat nmsStatistic;
        if (statistic.getType() == Statistic.Type.BLOCK) {
            Preconditions.checkArgument(material.isBlock(), "Material %s must be a block", material);
            final BlockType blockType = material.asBlockType();
            nmsStatistic = getBlockTypeStatistic(statistic, blockType);
        }
        else {
            if (statistic.getType() != Statistic.Type.ITEM) {
                throw new IllegalArgumentException("This statistic does not take a Material parameter");
            }
            Preconditions.checkArgument(material.isItem(), "Material %s must be an item", material);
            final ItemType itemType = material.asItemType();
            nmsStatistic = getItemTypeStatistic(statistic, itemType);
        }
        Preconditions.checkArgument(nmsStatistic != null, "The supplied Material %s does not have a corresponding statistic", material);
        return manager.getValue(nmsStatistic);
    }
    
    public static void incrementStatistic(final ServerStatsCounter manager, final Statistic statistic, final Material material, final int amount, final ServerPlayer player) {
        Preconditions.checkArgument(amount > 0, (Object)"Amount must be greater than 0");
        setStatistic(manager, statistic, material, getStatistic(manager, statistic, material) + amount, player);
    }
    
    public static void decrementStatistic(final ServerStatsCounter manager, final Statistic statistic, final Material material, final int amount, final ServerPlayer player) {
        Preconditions.checkArgument(amount > 0, (Object)"Amount must be greater than 0");
        setStatistic(manager, statistic, material, getStatistic(manager, statistic, material) - amount, player);
    }
    
    public static void setStatistic(final ServerStatsCounter manager, final Statistic statistic, final Material material, final int newValue, final ServerPlayer player) {
        Preconditions.checkArgument(statistic != null, (Object)"Statistic cannot be null");
        Preconditions.checkArgument(material != null, (Object)"Material cannot be null");
        Preconditions.checkArgument(newValue >= 0, (Object)"Value must be greater than or equal to 0");
        Stat nmsStatistic;
        if (statistic.getType() == Statistic.Type.BLOCK) {
            Preconditions.checkArgument(material.isBlock(), "Material %s must be a block", material);
            final BlockType blockType = material.asBlockType();
            nmsStatistic = getBlockTypeStatistic(statistic, blockType);
        }
        else {
            if (statistic.getType() != Statistic.Type.ITEM) {
                throw new IllegalArgumentException("This statistic does not take a Material parameter");
            }
            Preconditions.checkArgument(material.isItem(), "Material %s must be an item", material);
            final ItemType itemType = material.asItemType();
            nmsStatistic = getItemTypeStatistic(statistic, itemType);
        }
        Preconditions.checkArgument(nmsStatistic != null, "The supplied Material %s does not have a corresponding statistic", material);
        manager.setValue(null, nmsStatistic, newValue);
        if (player != null) {
            player.level().getCraftServer().getScoreboardManager().forAllObjectives(nmsStatistic, player, score -> score.set(newValue));
        }
    }
    
    public static void incrementStatistic(final ServerStatsCounter manager, final Statistic statistic, final EntityType entityType, final ServerPlayer player) {
        incrementStatistic(manager, statistic, entityType, 1, player);
    }
    
    public static void decrementStatistic(final ServerStatsCounter manager, final Statistic statistic, final EntityType entityType, final ServerPlayer player) {
        decrementStatistic(manager, statistic, entityType, 1, player);
    }
    
    public static int getStatistic(final ServerStatsCounter manager, final Statistic statistic, final EntityType entityType) {
        Preconditions.checkArgument(statistic != null, (Object)"Statistic cannot be null");
        Preconditions.checkArgument(entityType != null, (Object)"EntityType cannot be null");
        Preconditions.checkArgument(statistic.getType() == Statistic.Type.ENTITY, (Object)"This statistic does not take an EntityType parameter");
        final Stat nmsStatistic = getEntityStatistic(statistic, entityType);
        Preconditions.checkArgument(nmsStatistic != null, "The supplied EntityType %s does not have a corresponding statistic", entityType);
        return manager.getValue(nmsStatistic);
    }
    
    public static void incrementStatistic(final ServerStatsCounter manager, final Statistic statistic, final EntityType entityType, final int amount, final ServerPlayer player) {
        Preconditions.checkArgument(amount > 0, (Object)"Amount must be greater than 0");
        setStatistic(manager, statistic, entityType, getStatistic(manager, statistic, entityType) + amount, player);
    }
    
    public static void decrementStatistic(final ServerStatsCounter manager, final Statistic statistic, final EntityType entityType, final int amount, final ServerPlayer player) {
        Preconditions.checkArgument(amount > 0, (Object)"Amount must be greater than 0");
        setStatistic(manager, statistic, entityType, getStatistic(manager, statistic, entityType) - amount, player);
    }
    
    public static void setStatistic(final ServerStatsCounter manager, final Statistic statistic, final EntityType entityType, final int newValue, final ServerPlayer player) {
        Preconditions.checkArgument(statistic != null, (Object)"Statistic cannot be null");
        Preconditions.checkArgument(entityType != null, (Object)"EntityType cannot be null");
        Preconditions.checkArgument(newValue >= 0, (Object)"Value must be greater than or equal to 0");
        Preconditions.checkArgument(statistic.getType() == Statistic.Type.ENTITY, (Object)"This statistic does not take an EntityType parameter");
        final Stat nmsStatistic = getEntityStatistic(statistic, entityType);
        Preconditions.checkArgument(nmsStatistic != null, "The supplied EntityType %s does not have a corresponding statistic", entityType);
        manager.setValue(null, nmsStatistic, newValue);
        if (player != null) {
            player.level().getCraftServer().getScoreboardManager().forAllObjectives(nmsStatistic, player, score -> score.set(newValue));
        }
    }
    
    static {
        final ImmutableBiMap.Builder<Identifier, Statistic> statisticBuilder = ImmutableBiMap.builder();
        for (final CraftStatistic statistic : values()) {
            statisticBuilder.put(statistic.minecraftKey, statistic.bukkit);
        }
        statistics = statisticBuilder.build();
    }
}
