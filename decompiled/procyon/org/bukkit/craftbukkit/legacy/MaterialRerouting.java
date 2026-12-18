// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.legacy;

import com.destroystokyo.paper.event.block.AnvilDamagedEvent;
import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
import io.papermc.paper.event.player.PlayerItemCooldownEvent;
import org.bukkit.entity.Minecart;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Collection;
import org.bukkit.inventory.meta.components.ToolComponent;
import org.bukkit.World;
import org.bukkit.craftbukkit.tag.CraftItemTag;
import org.bukkit.craftbukkit.tag.CraftBlockTag;
import org.bukkit.Keyed;
import org.bukkit.Tag;
import org.bukkit.Server;
import org.bukkit.RegionAccessor;
import org.bukkit.OfflinePlayer;
import org.bukkit.ChunkSnapshot;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.legacy.reroute.RerouteStatic;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.inventory.StonecuttingRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.ItemFactory;
import org.bukkit.inventory.ItemStack;
import java.util.HashMap;
import org.bukkit.inventory.Inventory;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.CookingRecipe;
import org.bukkit.inventory.meta.BlockDataMeta;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.Statistic;
import org.bukkit.event.player.PlayerStatisticIncrementEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerBucketEvent;
import org.bukkit.event.inventory.FurnaceExtractEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.block.BlockCanBuildEvent;
import org.bukkit.entity.Steerable;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.Piglin;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Set;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Animals;
import org.bukkit.enchantments.EnchantmentTarget;
import org.bukkit.block.Jukebox;
import java.util.List;
import java.util.Iterator;
import java.util.EnumMap;
import java.util.Map;
import org.bukkit.block.DecoratedPot;
import org.bukkit.block.BlockState;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.legacy.reroute.InjectPluginVersion;
import org.bukkit.block.data.BlockData;
import org.bukkit.material.MaterialData;
import org.bukkit.craftbukkit.util.ApiVersion;
import org.bukkit.Material;

public class MaterialRerouting
{
    private static Material transformFromBlockType(final Material blockType, final ApiVersion version) {
        if (blockType == null) {
            return null;
        }
        if (version.isOlderThan(ApiVersion.FLATTENING)) {
            return CraftLegacy.toLegacyData(blockType, false).getItemType();
        }
        return blockType;
    }
    
    private static Material transformFromItemType(final Material itemType, final ApiVersion version) {
        if (itemType == null) {
            return null;
        }
        if (version.isOlderThan(ApiVersion.FLATTENING)) {
            return CraftLegacy.toLegacyData(itemType, true).getItemType();
        }
        return itemType;
    }
    
    private static Material transformToBlockType(final Material material) {
        if (material == null) {
            return null;
        }
        if (material.isLegacy()) {
            return CraftLegacy.fromLegacy(new MaterialData(material), false);
        }
        return material;
    }
    
    private static Material transformToItemType(final Material material) {
        if (material == null) {
            return null;
        }
        if (material.isLegacy()) {
            return CraftLegacy.fromLegacy(new MaterialData(material), true);
        }
        return material;
    }
    
    public static Material getMaterial(final BlockData blockData, @InjectPluginVersion final ApiVersion version) {
        return transformFromBlockType(blockData.getMaterial(), version);
    }
    
    public static Material getPlacementMaterial(final BlockData blockData, @InjectPluginVersion final ApiVersion version) {
        return transformFromItemType(blockData.getPlacementMaterial(), version);
    }
    
    public static Material getType(final Block block, @InjectPluginVersion final ApiVersion version) {
        return transformFromBlockType(block.getType(), version);
    }
    
    public static void setType(final Block block, final Material type) {
        block.setType(transformToBlockType(type));
    }
    
    public static void setType(final Block block, final Material type, final boolean applyPhysics) {
        block.setType(transformToBlockType(type), applyPhysics);
    }
    
    public static Material getType(final BlockState blockState, @InjectPluginVersion final ApiVersion version) {
        return transformFromBlockType(blockState.getType(), version);
    }
    
    public static void setType(final BlockState blockState, final Material type) {
        blockState.setType(transformToBlockType(type));
    }
    
    public static void setSherd(final DecoratedPot decoratedPot, final DecoratedPot.Side side, final Material sherd) {
        decoratedPot.setSherd(side, transformToItemType(sherd));
    }
    
    public static Material getSherd(final DecoratedPot decoratedPot, final DecoratedPot.Side side, @InjectPluginVersion final ApiVersion version) {
        return transformFromItemType(decoratedPot.getSherd(side), version);
    }
    
    public static Map<DecoratedPot.Side, Material> getSherds(final DecoratedPot decoratedPot, @InjectPluginVersion final ApiVersion version) {
        final Map<DecoratedPot.Side, Material> result = new EnumMap<DecoratedPot.Side, Material>(DecoratedPot.Side.class);
        for (final Map.Entry<DecoratedPot.Side, Material> entry : decoratedPot.getSherds().entrySet()) {
            result.put(entry.getKey(), transformFromItemType(entry.getValue(), version));
        }
        return result;
    }
    
    @Deprecated
    public static List<Material> getShards(final DecoratedPot decoratedPot, @InjectPluginVersion final ApiVersion version) {
        return decoratedPot.getSherds().values().stream().map(shard -> transformFromItemType(shard, version)).toList();
    }
    
    public static void setPlaying(final Jukebox jukebox, final Material record) {
        jukebox.setPlaying(transformToItemType(record));
    }
    
    public static Material getPlaying(final Jukebox jukebox, @InjectPluginVersion final ApiVersion version) {
        return transformFromItemType(jukebox.getPlaying(), version);
    }
    
    public static boolean includes(final EnchantmentTarget enchantmentTarget, final Material item) {
        return enchantmentTarget.includes(transformToItemType(item));
    }
    
    public static boolean isBreedItem(final Animals animals, final Material material) {
        return animals.isBreedItem(transformToItemType(material));
    }
    
    public static Material getMaterial(final Boat.Type type, @InjectPluginVersion final ApiVersion version) {
        return transformFromItemType(type.getMaterial(), version);
    }
    
    @Deprecated
    public static Material getMaterial(final FallingBlock fallingBlock, @InjectPluginVersion final ApiVersion version) {
        return transformFromBlockType(fallingBlock.getBlockData().getMaterial(), version);
    }
    
    public static boolean hasCooldown(final HumanEntity humanEntity, final Material material) {
        return humanEntity.hasCooldown(transformToItemType(material));
    }
    
    public static int getCooldown(final HumanEntity humanEntity, final Material material) {
        return humanEntity.getCooldown(transformToItemType(material));
    }
    
    public static void setCooldown(final HumanEntity humanEntity, final Material material, final int ticks) {
        humanEntity.setCooldown(transformToItemType(material), ticks);
    }
    
    public static List<Block> getLineOfSight(final LivingEntity livingEntity, final Set<Material> transparent, final int maxDistance) {
        if (transparent == null) {
            return livingEntity.getLineOfSight(null, maxDistance);
        }
        return livingEntity.getLineOfSight((Set<Material>)transparent.stream().map((Function<? super Object, ?>)MaterialRerouting::transformToBlockType).collect((Collector<? super Object, ?, Set<? super Object>>)Collectors.toSet()), maxDistance);
    }
    
    public static Block getTargetBlock(final LivingEntity livingEntity, final Set<Material> transparent, final int maxDistance) {
        if (transparent == null) {
            return livingEntity.getTargetBlock(null, maxDistance);
        }
        return livingEntity.getTargetBlock((Set<Material>)transparent.stream().map((Function<? super Object, ?>)MaterialRerouting::transformToBlockType).collect((Collector<? super Object, ?, Set<? super Object>>)Collectors.toSet()), maxDistance);
    }
    
    public static List<Block> getLastTwoTargetBlocks(final LivingEntity livingEntity, final Set<Material> transparent, final int maxDistance) {
        if (transparent == null) {
            return livingEntity.getLastTwoTargetBlocks(null, maxDistance);
        }
        return livingEntity.getLastTwoTargetBlocks((Set<Material>)transparent.stream().map((Function<? super Object, ?>)MaterialRerouting::transformToBlockType).collect((Collector<? super Object, ?, Set<? super Object>>)Collectors.toSet()), maxDistance);
    }
    
    public static boolean addBarterMaterial(final Piglin piglin, final Material material) {
        return piglin.addBarterMaterial(transformToItemType(material));
    }
    
    public static boolean removeBarterMaterial(final Piglin piglin, final Material material) {
        return piglin.removeBarterMaterial(transformToItemType(material));
    }
    
    public static boolean addMaterialOfInterest(final Piglin piglin, final Material material) {
        return piglin.addMaterialOfInterest(transformToItemType(material));
    }
    
    public static boolean removeMaterialOfInterest(final Piglin piglin, final Material material) {
        return piglin.removeMaterialOfInterest(transformToItemType(material));
    }
    
    public static Set<Material> getInterestList(final Piglin piglin, @InjectPluginVersion final ApiVersion version) {
        return piglin.getInterestList().stream().map(item -> transformFromItemType(item, version)).collect((Collector<? super Object, ?, Set<Material>>)Collectors.toSet());
    }
    
    public static Set<Material> getBarterList(final Piglin piglin, @InjectPluginVersion final ApiVersion version) {
        return piglin.getBarterList().stream().map(item -> transformFromItemType(item, version)).collect((Collector<? super Object, ?, Set<Material>>)Collectors.toSet());
    }
    
    @Deprecated
    public static void sendBlockChange(final Player player, final Location location, final Material material, final byte data) {
        player.sendBlockChange(location, CraftBlockData.fromData(CraftMagicNumbers.getBlock(material, data)));
    }
    
    public static Material getSteerMaterial(final Steerable steerable, @InjectPluginVersion final ApiVersion version) {
        return transformFromItemType(steerable.getSteerMaterial(), version);
    }
    
    public static Material getMaterial(final BlockCanBuildEvent blockCanBuildEvent, @InjectPluginVersion final ApiVersion version) {
        return transformFromBlockType(blockCanBuildEvent.getMaterial(), version);
    }
    
    public static Material getChangedType(final BlockPhysicsEvent blockPhysicsEvent, @InjectPluginVersion final ApiVersion version) {
        return transformFromBlockType(blockPhysicsEvent.getChangedType(), version);
    }
    
    public static Material getTo(final EntityChangeBlockEvent entityChangeBlockEvent, @InjectPluginVersion final ApiVersion version) {
        return transformFromBlockType(entityChangeBlockEvent.getTo(), version);
    }
    
    public static Material getItemType(final FurnaceExtractEvent furnaceExtractEvent, @InjectPluginVersion final ApiVersion version) {
        return transformFromItemType(furnaceExtractEvent.getItemType(), version);
    }
    
    public static Material getBucket(final PlayerBucketEvent playerBucketEvent, @InjectPluginVersion final ApiVersion version) {
        return transformFromItemType(playerBucketEvent.getBucket(), version);
    }
    
    public static Material getMaterial(final PlayerInteractEvent playerInteractEvent, @InjectPluginVersion final ApiVersion version) {
        return transformFromItemType(playerInteractEvent.getMaterial(), version);
    }
    
    public static Material getMaterial(final PlayerStatisticIncrementEvent playerStatisticIncrementEvent, @InjectPluginVersion final ApiVersion version) {
        if (playerStatisticIncrementEvent.getStatistic().getType() == Statistic.Type.BLOCK) {
            return transformFromBlockType(playerStatisticIncrementEvent.getMaterial(), version);
        }
        if (playerStatisticIncrementEvent.getStatistic().getType() == Statistic.Type.ITEM) {
            return transformFromItemType(playerStatisticIncrementEvent.getMaterial(), version);
        }
        return transformFromBlockType(playerStatisticIncrementEvent.getMaterial(), version);
    }
    
    public static void setBlock(final ChunkGenerator.ChunkData chunkData, final int x, final int y, final int z, final Material material) {
        chunkData.setBlock(x, y, z, transformToBlockType(material));
    }
    
    public static void setRegion(final ChunkGenerator.ChunkData chunkData, final int xMin, final int yMin, final int zMin, final int xMax, final int yMax, final int zMax, final Material material) {
        chunkData.setRegion(xMin, yMin, zMin, xMax, yMax, zMax, transformToBlockType(material));
    }
    
    public static Material getType(final ChunkGenerator.ChunkData chunkData, final int x, final int y, final int z, @InjectPluginVersion final ApiVersion version) {
        return transformFromBlockType(chunkData.getType(x, y, z), version);
    }
    
    public static BlockData getBlockData(final BlockDataMeta blockDataMeta, final Material material) {
        return blockDataMeta.getBlockData(transformToBlockType(material));
    }
    
    public static CookingRecipe<?> setInput(final CookingRecipe<?> cookingRecipe, final Material material) {
        return cookingRecipe.setInput(transformToItemType(material));
    }
    
    public static FurnaceRecipe setInput(final FurnaceRecipe furnaceRecipe, final Material material) {
        return furnaceRecipe.setInput(transformToItemType(material));
    }
    
    @Deprecated
    public static FurnaceRecipe setInput(final FurnaceRecipe furnaceRecipe, final Material material, final int data) {
        return furnaceRecipe.setInput(CraftItemType.minecraftToBukkit(CraftMagicNumbers.getItem(material, (short)data)));
    }
    
    public static boolean contains(final Inventory inventory, final Material material) {
        return inventory.contains(transformToItemType(material));
    }
    
    public static boolean contains(final Inventory inventory, final Material material, final int amount) {
        return inventory.contains(transformToItemType(material), amount);
    }
    
    public static HashMap<Integer, ? extends ItemStack> all(final Inventory inventory, final Material material) {
        return inventory.all(transformToItemType(material));
    }
    
    public static int first(final Inventory inventory, final Material material) {
        return inventory.first(transformToItemType(material));
    }
    
    public static void remove(final Inventory inventory, final Material material) {
        inventory.remove(transformToItemType(material));
    }
    
    public static ItemMeta getItemMeta(final ItemFactory itemFactory, final Material material) {
        return itemFactory.getItemMeta(transformToItemType(material));
    }
    
    public static boolean isApplicable(final ItemFactory itemFactory, final ItemMeta itemMeta, final Material material) {
        return itemFactory.isApplicable(itemMeta, transformToItemType(material));
    }
    
    public static ItemMeta asMetaFor(final ItemFactory itemFactory, final ItemMeta itemMeta, final Material material) {
        return itemFactory.asMetaFor(itemMeta, transformToItemType(material));
    }
    
    public static Material getSpawnEgg(final ItemFactory itemFactory, final EntityType entityType, @InjectPluginVersion final ApiVersion version) {
        return transformFromItemType(itemFactory.getSpawnEgg(entityType), version);
    }
    
    public static Material getType(final ItemStack itemStack, @InjectPluginVersion final ApiVersion version) {
        return transformFromItemType(itemStack.getType(), version);
    }
    
    public static void setType(final ItemStack itemStack, final Material material) {
        itemStack.setType(transformToItemType(material));
    }
    
    public static List<Material> getChoices(final RecipeChoice.MaterialChoice materialChoice, @InjectPluginVersion final ApiVersion version) {
        return materialChoice.getChoices().stream().map(m -> transformFromItemType(m, version)).toList();
    }
    
    public static ShapedRecipe setIngredient(final ShapedRecipe shapedRecipe, final char key, final Material material) {
        return shapedRecipe.setIngredient(key, transformToItemType(material));
    }
    
    @Deprecated
    public static ShapedRecipe setIngredient(final ShapedRecipe shapedRecipe, final char key, final Material material, final int raw) {
        return shapedRecipe.setIngredient(key, CraftItemType.minecraftToBukkit(CraftMagicNumbers.getItem(material, (short)raw)));
    }
    
    public static ShapelessRecipe addIngredient(final ShapelessRecipe shapelessRecipe, final Material material) {
        return shapelessRecipe.addIngredient(transformToItemType(material));
    }
    
    @Deprecated
    public static ShapelessRecipe addIngredient(final ShapelessRecipe shapelessRecipe, final Material material, final int raw) {
        return shapelessRecipe.addIngredient(CraftItemType.minecraftToBukkit(CraftMagicNumbers.getItem(material, (short)raw)));
    }
    
    public static ShapelessRecipe addIngredient(final ShapelessRecipe shapelessRecipe, final int count, final Material material) {
        return shapelessRecipe.addIngredient(count, transformToItemType(material));
    }
    
    @Deprecated
    public static ShapelessRecipe addIngredient(final ShapelessRecipe shapelessRecipe, final int count, final Material material, final int raw) {
        return shapelessRecipe.addIngredient(count, CraftItemType.minecraftToBukkit(CraftMagicNumbers.getItem(material, (short)raw)));
    }
    
    public static ShapelessRecipe removeIngredient(final ShapelessRecipe shapelessRecipe, final Material material) {
        return shapelessRecipe.removeIngredient(transformToItemType(material));
    }
    
    public static ShapelessRecipe removeIngredient(final ShapelessRecipe shapelessRecipe, final int count, final Material material) {
        return shapelessRecipe.removeIngredient(count, transformToItemType(material));
    }
    
    @Deprecated
    public static ShapelessRecipe removeIngredient(final ShapelessRecipe shapelessRecipe, final Material material, final int raw) {
        return shapelessRecipe.removeIngredient(CraftItemType.minecraftToBukkit(CraftMagicNumbers.getItem(material, (short)raw)));
    }
    
    @Deprecated
    public static ShapelessRecipe removeIngredient(final ShapelessRecipe shapelessRecipe, final int count, final Material material, final int raw) {
        return shapelessRecipe.removeIngredient(count, CraftItemType.minecraftToBukkit(CraftMagicNumbers.getItem(material, (short)raw)));
    }
    
    public static StonecuttingRecipe setInput(final StonecuttingRecipe stonecuttingRecipe, final Material material) {
        return stonecuttingRecipe.setInput(transformToItemType(material));
    }
    
    @RerouteStatic("org/bukkit/scoreboard/Criteria")
    public static Criteria statistic(final Statistic statistic, final Material material) {
        if (statistic.getType() == Statistic.Type.BLOCK) {
            return Criteria.statistic(statistic, transformToBlockType(material));
        }
        if (statistic.getType() == Statistic.Type.ITEM) {
            return Criteria.statistic(statistic, transformToItemType(material));
        }
        return Criteria.statistic(statistic, transformToBlockType(material));
    }
    
    @RerouteStatic("org/bukkit/Bukkit")
    public static BlockData createBlockData(final Material material) {
        return Bukkit.createBlockData(transformToBlockType(material));
    }
    
    @RerouteStatic("org/bukkit/Bukkit")
    public static BlockData createBlockData(final Material material, final Consumer<? super BlockData> consumer) {
        return Bukkit.createBlockData(transformToBlockType(material), consumer);
    }
    
    @RerouteStatic("org/bukkit/Bukkit")
    public static BlockData createBlockData(final Material material, final String data) {
        return Bukkit.createBlockData(transformToBlockType(material), data);
    }
    
    public static Material getBlockType(final ChunkSnapshot chunkSnapshot, final int x, final int y, final int z, @InjectPluginVersion final ApiVersion version) {
        return transformFromBlockType(chunkSnapshot.getBlockType(x, y, z), version);
    }
    
    public static void incrementStatistic(final OfflinePlayer offlinePlayer, final Statistic statistic, final Material material) {
        if (statistic.getType() == Statistic.Type.BLOCK) {
            offlinePlayer.incrementStatistic(statistic, transformToBlockType(material));
        }
        else if (statistic.getType() == Statistic.Type.ITEM) {
            offlinePlayer.incrementStatistic(statistic, transformToItemType(material));
        }
        else {
            offlinePlayer.incrementStatistic(statistic, transformToBlockType(material));
        }
    }
    
    public static void decrementStatistic(final OfflinePlayer offlinePlayer, final Statistic statistic, final Material material) {
        if (statistic.getType() == Statistic.Type.BLOCK) {
            offlinePlayer.decrementStatistic(statistic, transformToBlockType(material));
        }
        else if (statistic.getType() == Statistic.Type.ITEM) {
            offlinePlayer.decrementStatistic(statistic, transformToItemType(material));
        }
        else {
            offlinePlayer.decrementStatistic(statistic, transformToBlockType(material));
        }
    }
    
    public static int getStatistic(final OfflinePlayer offlinePlayer, final Statistic statistic, final Material material) {
        if (statistic.getType() == Statistic.Type.BLOCK) {
            return offlinePlayer.getStatistic(statistic, transformToBlockType(material));
        }
        if (statistic.getType() == Statistic.Type.ITEM) {
            return offlinePlayer.getStatistic(statistic, transformToItemType(material));
        }
        return offlinePlayer.getStatistic(statistic, transformToBlockType(material));
    }
    
    public static void incrementStatistic(final OfflinePlayer offlinePlayer, final Statistic statistic, final Material material, final int amount) {
        if (statistic.getType() == Statistic.Type.BLOCK) {
            offlinePlayer.incrementStatistic(statistic, transformToBlockType(material), amount);
        }
        else if (statistic.getType() == Statistic.Type.ITEM) {
            offlinePlayer.incrementStatistic(statistic, transformToItemType(material), amount);
        }
        else {
            offlinePlayer.incrementStatistic(statistic, transformToBlockType(material), amount);
        }
    }
    
    public static void decrementStatistic(final OfflinePlayer offlinePlayer, final Statistic statistic, final Material material, final int amount) {
        if (statistic.getType() == Statistic.Type.BLOCK) {
            offlinePlayer.decrementStatistic(statistic, transformToBlockType(material), amount);
        }
        else if (statistic.getType() == Statistic.Type.ITEM) {
            offlinePlayer.decrementStatistic(statistic, transformToItemType(material), amount);
        }
        else {
            offlinePlayer.decrementStatistic(statistic, transformToBlockType(material), amount);
        }
    }
    
    public static void setStatistic(final OfflinePlayer offlinePlayer, final Statistic statistic, final Material material, final int newValue) {
        if (statistic.getType() == Statistic.Type.BLOCK) {
            offlinePlayer.setStatistic(statistic, transformToBlockType(material), newValue);
        }
        else if (statistic.getType() == Statistic.Type.ITEM) {
            offlinePlayer.setStatistic(statistic, transformToItemType(material), newValue);
        }
        else {
            offlinePlayer.setStatistic(statistic, transformToBlockType(material), newValue);
        }
    }
    
    public static Material getType(final RegionAccessor regionAccessor, final Location location, @InjectPluginVersion final ApiVersion version) {
        return transformFromBlockType(regionAccessor.getType(location), version);
    }
    
    public static Material getType(final RegionAccessor regionAccessor, final int x, final int y, final int z, @InjectPluginVersion final ApiVersion version) {
        return transformFromBlockType(regionAccessor.getType(x, y, z), version);
    }
    
    public static void setType(final RegionAccessor regionAccessor, final Location location, final Material material) {
        regionAccessor.setType(location, transformToBlockType(material));
    }
    
    public static void setType(final RegionAccessor regionAccessor, final int x, final int y, final int z, final Material material) {
        regionAccessor.setType(x, y, z, transformToBlockType(material));
    }
    
    public static BlockData createBlockData(final Server server, final Material material) {
        return server.createBlockData(transformToBlockType(material));
    }
    
    public static BlockData createBlockData(final Server server, final Material material, final Consumer<? super BlockData> consumer) {
        return server.createBlockData(transformToBlockType(material), consumer);
    }
    
    public static BlockData createBlockData(final Server server, final Material material, final String data) {
        return server.createBlockData(transformToBlockType(material), data);
    }
    
    public static <T extends Keyed> boolean isTagged(final Tag<T> tag, final T item) {
        if (tag instanceof CraftBlockTag) {
            return tag.isTagged((T)transformToBlockType((Material)item));
        }
        if (tag instanceof CraftItemTag) {
            return tag.isTagged((T)transformToItemType((Material)item));
        }
        return tag.isTagged(item);
    }
    
    public static <T extends Keyed> Set<T> getValues(final Tag<T> tag, @InjectPluginVersion final ApiVersion version) {
        final Set<T> values = tag.getValues();
        if (values.isEmpty()) {
            return values;
        }
        if (tag instanceof CraftBlockTag) {
            return values.stream().map(val -> val).map(val -> transformFromBlockType(val, version)).map(val -> val).collect((Collector<? super Object, ?, Set<T>>)Collectors.toSet());
        }
        if (tag instanceof CraftItemTag) {
            return values.stream().map(val -> val).map(val -> transformFromItemType(val, version)).map(val -> val).collect((Collector<? super Object, ?, Set<T>>)Collectors.toSet());
        }
        return values;
    }
    
    @Deprecated
    public static FallingBlock spawnFallingBlock(final World world, final Location location, final Material material, final byte data) {
        return world.spawnFallingBlock(location, CraftBlockData.fromData(CraftMagicNumbers.getBlock(material, data)));
    }
    
    public static ToolComponent.ToolRule addRule(final ToolComponent toolComponent, final Material block, final Float speed, final Boolean correctForDrops) {
        return toolComponent.addRule(transformToBlockType(block), speed, correctForDrops);
    }
    
    public static ToolComponent.ToolRule addRule(final ToolComponent toolComponent, final Collection<Material> blocks, final Float speed, final Boolean correctForDrops) {
        return toolComponent.addRule((Collection<Material>)blocks.stream().map((Function<? super Material, ?>)MaterialRerouting::transformToBlockType).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList()), speed, correctForDrops);
    }
    
    public static Collection<Material> getBlocks(final ToolComponent.ToolRule toolRule, @InjectPluginVersion final ApiVersion version) {
        return (Collection<Material>)toolRule.getBlocks().stream().map(val -> transformFromBlockType(val, version)).toList();
    }
    
    public static void setBlocks(final ToolComponent.ToolRule toolRule, final Material block) {
        toolRule.setBlocks(transformToBlockType(block));
    }
    
    public static void setBlocks(final ToolComponent.ToolRule toolRule, final Collection<Material> blocks) {
        toolRule.setBlocks((Collection<Material>)blocks.stream().map((Function<? super Material, ?>)MaterialRerouting::transformToBlockType).toList());
    }
    
    private static <I, O> Set<O> mapSet(final Set<I> input, final Function<I, O> mapper) {
        final Set<O> output = new ObjectOpenHashSet<O>(input.size());
        for (final I i : input) {
            output.add(mapper.apply(i));
        }
        return output;
    }
    
    public static Material getMinecartMaterial(final Minecart minecart, @InjectPluginVersion final ApiVersion version) {
        return minecart.getMinecartMaterial();
    }
    
    public static Material getBoatMaterial(final Boat boat, @InjectPluginVersion final ApiVersion version) {
        return boat.getBoatMaterial();
    }
    
    public static Material getType(final PlayerItemCooldownEvent event, @InjectPluginVersion final ApiVersion version) {
        return event.getType();
    }
    
    public static Collection<Material> getInfiniburn(final World world, @InjectPluginVersion final ApiVersion version) {
        return world.getInfiniburn();
    }
    
    public static Set<Material> getTypes(final PlayerArmorChangeEvent.SlotType slotType, @InjectPluginVersion final ApiVersion apiVersion) {
        if (apiVersion.isNewerThanOrSameAs(ApiVersion.FLATTENING)) {
            return slotType.getTypes();
        }
        return mapSet(slotType.getTypes(), MaterialRerouting::transformToItemType);
    }
    
    @RerouteStatic("com/destroystokyo/paper/event/player/PlayerArmorChangeEvent$SlotType")
    public static PlayerArmorChangeEvent.SlotType getByMaterial(final Material material) {
        return PlayerArmorChangeEvent.SlotType.getByMaterial(transformToItemType(material));
    }
    
    @RerouteStatic("com/destroystokyo/paper/event/player/PlayerArmorChangeEvent$SlotType")
    public static boolean isEquipable(final Material material) {
        return PlayerArmorChangeEvent.SlotType.isEquipable(transformToItemType(material));
    }
    
    public static Material getMaterial(final AnvilDamagedEvent.DamageState damageState) {
        return damageState.getMaterial();
    }
    
    @RerouteStatic("com/destroystokyo/paper/event/block/AnvilDamagedEvent$DamageState")
    public static AnvilDamagedEvent.DamageState getState(final Material material) {
        return AnvilDamagedEvent.DamageState.getState(material);
    }
    
    public static ItemStack withType(final ItemStack itemStack, final Material material) {
        return itemStack.withType(material);
    }
    
    @RerouteStatic("org/bukkit/inventory/ItemStack")
    public static ItemStack of(final Material material) {
        return ItemStack.of(material);
    }
    
    @RerouteStatic("org/bukkit/inventory/ItemStack")
    public static ItemStack of(final Material material, final int amount) {
        return ItemStack.of(material, amount);
    }
    
    public static Set<Material> getCanDestroy(final ItemMeta meta) {
        return meta.getCanDestroy();
    }
    
    public static void setCanDestroy(final ItemMeta meta, final Set<Material> materials) {
        meta.setCanDestroy(materials);
    }
    
    public static Set<Material> getCanPlaceOn(final ItemMeta meta) {
        return meta.getCanPlaceOn();
    }
    
    public static void setCanPlaceOn(final ItemMeta meta, final Set<Material> materials) {
        meta.setCanPlaceOn(materials);
    }
}
