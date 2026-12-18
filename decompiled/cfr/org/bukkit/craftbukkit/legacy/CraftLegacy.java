/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.legacy;

import com.google.common.base.Preconditions;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.BlockStateData;
import net.minecraft.util.datafix.fixes.ItemIdFix;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import org.bukkit.Material;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.entity.EntityType;
import org.bukkit.material.MaterialData;
import org.slf4j.Logger;

@Deprecated
public final class CraftLegacy {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<Byte, Material> SPAWN_EGGS = new HashMap<Byte, Material>();
    private static final Set<String> whitelistedStates = new HashSet<String>(Arrays.asList("explode", "check_decay", "decayable", "facing"));
    private static final Map<MaterialData, Item> materialToItem = new HashMap<MaterialData, Item>(16384);
    private static final Map<Item, MaterialData> itemToMaterial = new HashMap<Item, MaterialData>(1024);
    private static final Map<MaterialData, BlockState> materialToData = new HashMap<MaterialData, BlockState>(4096);
    private static final Map<BlockState, MaterialData> dataToMaterial = new HashMap<BlockState, MaterialData>(4096);
    private static final Map<MaterialData, Block> materialToBlock = new HashMap<MaterialData, Block>(4096);
    private static final Map<Block, MaterialData> blockToMaterial = new HashMap<Block, MaterialData>(1024);
    private static transient /* synthetic */ String BPJONCCnjl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftLegacy() {
    }

    public static Material toLegacy(Material material) {
        if (material == null || material.isLegacy()) {
            return material;
        }
        return CraftLegacy.toLegacyData(material).getItemType();
    }

    public static MaterialData toLegacyData(Material material) {
        return CraftLegacy.toLegacyData(material, false);
    }

    public static MaterialData toLegacyData(Material material, boolean itemPriority) {
        Item item;
        Preconditions.checkArgument(!material.isLegacy(), "toLegacy on legacy Material");
        MaterialData mappedData = null;
        if (itemPriority) {
            item = CraftMagicNumbers.getItem(material);
            mappedData = itemToMaterial.get(item);
        }
        if (mappedData == null && material.isBlock()) {
            Block block = CraftMagicNumbers.getBlock(material);
            BlockState state = block.defaultBlockState();
            mappedData = dataToMaterial.get(state);
            if (mappedData == null && (mappedData = blockToMaterial.get(block)) == null) {
                mappedData = itemToMaterial.get(block.asItem());
            }
        } else if (!itemPriority) {
            item = CraftMagicNumbers.getItem(material);
            mappedData = itemToMaterial.get(item);
        }
        return mappedData == null ? new MaterialData(Material.LEGACY_AIR) : mappedData;
    }

    public static BlockState fromLegacyData(Material material, byte data) {
        Preconditions.checkArgument(material.isLegacy(), "fromLegacyData on modern Material");
        MaterialData materialData = new MaterialData(material, data);
        BlockState converted = materialToData.get(materialData);
        if (converted != null) {
            return converted;
        }
        Block convertedBlock = materialToBlock.get(materialData);
        if (convertedBlock != null) {
            return convertedBlock.defaultBlockState();
        }
        return Blocks.AIR.defaultBlockState();
    }

    public static Item fromLegacyData(Material material, short data) {
        Preconditions.checkArgument(material.isLegacy(), "fromLegacyData on modern Material. Did you forget to define a modern (1.13+) api-version in your plugin.yml?");
        MaterialData materialData = new MaterialData(material, (byte)data);
        Item convertedItem = materialToItem.get(materialData);
        if (convertedItem != null) {
            return convertedItem;
        }
        if (material.isBlock()) {
            BlockState converted = materialToData.get(materialData);
            if (converted != null) {
                return converted.getBlock().asItem();
            }
            Block convertedBlock = materialToBlock.get(materialData);
            if (convertedBlock != null) {
                return convertedBlock.asItem();
            }
        }
        return Items.AIR;
    }

    public static byte toLegacyData(BlockState state) {
        return CraftLegacy.toLegacy(state).getData();
    }

    public static Material toLegacyMaterial(BlockState state) {
        return CraftLegacy.toLegacy(state).getItemType();
    }

    public static MaterialData toLegacy(BlockState state) {
        MaterialData mappedData = dataToMaterial.get(state);
        if (mappedData == null) {
            mappedData = blockToMaterial.get(state.getBlock());
        }
        return mappedData == null ? new MaterialData(Material.LEGACY_AIR) : mappedData;
    }

    public static Material fromLegacy(Material material) {
        if (material == null || !material.isLegacy()) {
            return material;
        }
        return CraftLegacy.fromLegacy(new MaterialData(material));
    }

    public static Material fromLegacy(MaterialData materialData) {
        return CraftLegacy.fromLegacy(materialData, false);
    }

    public static Material fromLegacy(MaterialData materialData, boolean itemPriority) {
        Item item;
        Material material = materialData.getItemType();
        if (material == null || !material.isLegacy()) {
            return material;
        }
        Material mappedData = null;
        if (itemPriority && (item = materialToItem.get(materialData)) != null) {
            mappedData = CraftMagicNumbers.getMaterial(item);
        }
        if (mappedData == null) {
            Block block;
            BlockState iblock = materialToData.get(materialData);
            if (iblock != null) {
                mappedData = CraftMagicNumbers.getMaterial(iblock.getBlock());
            }
            if (mappedData == null && (block = materialToBlock.get(materialData)) != null) {
                mappedData = CraftMagicNumbers.getMaterial(block);
            }
        }
        if (!itemPriority && mappedData == null && (item = materialToItem.get(materialData)) != null) {
            mappedData = CraftMagicNumbers.getMaterial(item);
        }
        return mappedData == null ? Material.AIR : mappedData;
    }

    public static Material[] values() {
        Material[] values = Material.values();
        return Arrays.copyOfRange(values, Material.LEGACY_AIR.ordinal(), values.length);
    }

    public static Material valueOf(String name) {
        return name.startsWith("LEGACY_") ? Material.valueOf(name) : Material.valueOf("LEGACY_" + name);
    }

    public static Material getMaterial(String name) {
        return name.startsWith("LEGACY_") ? Material.getMaterial(name) : Material.getMaterial("LEGACY_" + name);
    }

    public static Material matchMaterial(String name) {
        return name.startsWith("LEGACY_") ? Material.matchMaterial(name) : Material.matchMaterial("LEGACY_" + name);
    }

    public static int ordinal(Material material) {
        Preconditions.checkArgument(material.isLegacy(), "ordinal on modern Material");
        return material.ordinal() - Material.LEGACY_AIR.ordinal();
    }

    public static String name(Material material) {
        return material.name().substring("LEGACY_".length());
    }

    public static String toString(Material material) {
        return CraftLegacy.name(material);
    }

    public static void init() {
    }

    private static boolean isBlock(Material material) {
        return 0 <= material.getId() && material.getId() < 256;
    }

    static {
        LOGGER.warn("Initializing Legacy Material Support. Unless you have legacy plugins and/or data this is a bug!");
        if (MinecraftServer.getServer() != null && MinecraftServer.getServer().isDebugging()) {
            new Exception().printStackTrace();
        }
        SPAWN_EGGS.put((byte)0, Material.PIG_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.BAT.getTypeId(), Material.BAT_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.BLAZE.getTypeId(), Material.BLAZE_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.CAVE_SPIDER.getTypeId(), Material.CAVE_SPIDER_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.CHICKEN.getTypeId(), Material.CHICKEN_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.COD.getTypeId(), Material.COD_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.COW.getTypeId(), Material.COW_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.CREEPER.getTypeId(), Material.CREEPER_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.DOLPHIN.getTypeId(), Material.DOLPHIN_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.DONKEY.getTypeId(), Material.DONKEY_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.ELDER_GUARDIAN.getTypeId(), Material.ELDER_GUARDIAN_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.ENDERMAN.getTypeId(), Material.ENDERMAN_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.ENDERMITE.getTypeId(), Material.ENDERMITE_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.EVOKER.getTypeId(), Material.EVOKER_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.GHAST.getTypeId(), Material.GHAST_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.GUARDIAN.getTypeId(), Material.GUARDIAN_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.HORSE.getTypeId(), Material.HORSE_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.HUSK.getTypeId(), Material.HUSK_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.LLAMA.getTypeId(), Material.LLAMA_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.MAGMA_CUBE.getTypeId(), Material.MAGMA_CUBE_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.MOOSHROOM.getTypeId(), Material.MOOSHROOM_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.MULE.getTypeId(), Material.MULE_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.OCELOT.getTypeId(), Material.OCELOT_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.PARROT.getTypeId(), Material.PARROT_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.PIG.getTypeId(), Material.PIG_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.PHANTOM.getTypeId(), Material.PHANTOM_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.POLAR_BEAR.getTypeId(), Material.POLAR_BEAR_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.PUFFERFISH.getTypeId(), Material.PUFFERFISH_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.RABBIT.getTypeId(), Material.RABBIT_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.SALMON.getTypeId(), Material.SALMON_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.SHEEP.getTypeId(), Material.SHEEP_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.SHULKER.getTypeId(), Material.SHULKER_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.SILVERFISH.getTypeId(), Material.SILVERFISH_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.SKELETON.getTypeId(), Material.SKELETON_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.SKELETON_HORSE.getTypeId(), Material.SKELETON_HORSE_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.SLIME.getTypeId(), Material.SLIME_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.SPIDER.getTypeId(), Material.SPIDER_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.SQUID.getTypeId(), Material.SQUID_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.STRAY.getTypeId(), Material.STRAY_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.TROPICAL_FISH.getTypeId(), Material.TROPICAL_FISH_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.TURTLE.getTypeId(), Material.TURTLE_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.VEX.getTypeId(), Material.VEX_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.VILLAGER.getTypeId(), Material.VILLAGER_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.VINDICATOR.getTypeId(), Material.VINDICATOR_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.WITCH.getTypeId(), Material.WITCH_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.WITHER_SKELETON.getTypeId(), Material.WITHER_SKELETON_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.WOLF.getTypeId(), Material.WOLF_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.ZOMBIE.getTypeId(), Material.ZOMBIE_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.ZOMBIE_HORSE.getTypeId(), Material.ZOMBIE_HORSE_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.ZOMBIFIED_PIGLIN.getTypeId(), Material.ZOMBIFIED_PIGLIN_SPAWN_EGG);
        SPAWN_EGGS.put((byte)EntityType.ZOMBIE_VILLAGER.getTypeId(), Material.ZOMBIE_VILLAGER_SPAWN_EGG);
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        for (Material material : Material.values()) {
            byte maxData;
            if (!material.isLegacy()) continue;
            if (CraftLegacy.isBlock(material)) {
                for (byte data = 0; data < 16; data = (byte)(data + 1)) {
                    String name;
                    Block block;
                    MaterialData matData = new MaterialData(material, data);
                    Dynamic<?> blockTag = BlockStateData.getTag(material.getId() << 4 | data);
                    blockTag = DataFixers.getDataFixer().update(References.BLOCK_STATE, blockTag, 100, CraftMagicNumbers.INSTANCE.getDataVersion());
                    if (blockTag.get("Name").asString("").contains("%%FILTER_ME%%") || (block = BuiltInRegistries.BLOCK.getValue(Identifier.parse(name = blockTag.get("Name").asString("")))) == null) continue;
                    BlockState blockData = block.defaultBlockState();
                    StateDefinition<Block, BlockState> states = block.getStateDefinition();
                    Optional<?> propMap = blockTag.getElement("Properties").result();
                    if (propMap.isPresent()) {
                        CompoundTag properties = (CompoundTag)propMap.get();
                        for (String dataKey : properties.keySet()) {
                            Property<?> state = states.getProperty(dataKey);
                            if (state == null) {
                                Preconditions.checkArgument(whitelistedStates.contains(dataKey), "No state for %s", (Object)dataKey);
                                continue;
                            }
                            Preconditions.checkState(properties.getString(dataKey).isPresent(), "Empty data string");
                            Optional<?> opt = state.getValue(properties.getStringOr(dataKey, ""));
                            Preconditions.checkArgument(opt.isPresent(), "No state value %s for %s", properties.getString(dataKey), (Object)dataKey);
                            blockData = (BlockState)blockData.setValue(state, (Comparable)opt.get());
                        }
                    }
                    if (block == Blocks.AIR) continue;
                    materialToData.put(matData, blockData);
                    if (!dataToMaterial.containsKey(blockData)) {
                        dataToMaterial.put(blockData, matData);
                    }
                    materialToBlock.put(matData, block);
                    if (blockToMaterial.containsKey(block)) continue;
                    blockToMaterial.put(block, matData);
                }
            }
            switch (material) {
                case LEGACY_WOOD_AXE: 
                case LEGACY_WOOD_HOE: 
                case LEGACY_WOOD_PICKAXE: 
                case LEGACY_WOOD_SPADE: 
                case LEGACY_WOOD_SWORD: 
                case LEGACY_STONE_AXE: 
                case LEGACY_STONE_HOE: 
                case LEGACY_STONE_PICKAXE: 
                case LEGACY_STONE_SPADE: 
                case LEGACY_STONE_SWORD: 
                case LEGACY_IRON_AXE: 
                case LEGACY_IRON_HOE: 
                case LEGACY_IRON_PICKAXE: 
                case LEGACY_IRON_SPADE: 
                case LEGACY_IRON_SWORD: 
                case LEGACY_GOLD_AXE: 
                case LEGACY_GOLD_HOE: 
                case LEGACY_GOLD_PICKAXE: 
                case LEGACY_GOLD_SPADE: 
                case LEGACY_GOLD_SWORD: 
                case LEGACY_DIAMOND_AXE: 
                case LEGACY_DIAMOND_HOE: 
                case LEGACY_DIAMOND_PICKAXE: 
                case LEGACY_DIAMOND_SPADE: 
                case LEGACY_DIAMOND_SWORD: 
                case LEGACY_LEATHER_HELMET: 
                case LEGACY_LEATHER_CHESTPLATE: 
                case LEGACY_LEATHER_LEGGINGS: 
                case LEGACY_LEATHER_BOOTS: 
                case LEGACY_CHAINMAIL_HELMET: 
                case LEGACY_CHAINMAIL_CHESTPLATE: 
                case LEGACY_CHAINMAIL_LEGGINGS: 
                case LEGACY_CHAINMAIL_BOOTS: 
                case LEGACY_IRON_HELMET: 
                case LEGACY_IRON_CHESTPLATE: 
                case LEGACY_IRON_LEGGINGS: 
                case LEGACY_IRON_BOOTS: 
                case LEGACY_GOLD_HELMET: 
                case LEGACY_GOLD_CHESTPLATE: 
                case LEGACY_GOLD_LEGGINGS: 
                case LEGACY_GOLD_BOOTS: 
                case LEGACY_DIAMOND_HELMET: 
                case LEGACY_DIAMOND_CHESTPLATE: 
                case LEGACY_DIAMOND_LEGGINGS: 
                case LEGACY_DIAMOND_BOOTS: 
                case LEGACY_FISHING_ROD: 
                case LEGACY_CARROT_STICK: 
                case LEGACY_BOW: 
                case LEGACY_SHEARS: 
                case LEGACY_FLINT_AND_STEEL: 
                case LEGACY_SHIELD: 
                case LEGACY_ELYTRA: {
                    byte by = 1;
                    break;
                }
                default: {
                    byte by = maxData = 16;
                }
            }
            if (material == Material.LEGACY_MONSTER_EGG) {
                maxData = 121;
            }
            for (byte data = 0; data < maxData; data = (byte)((byte)(data + 1))) {
                Item newMaterial;
                if (material == Material.LEGACY_MONSTER_EGG || ItemIdFix.getItem(material.getId()) == null) continue;
                MaterialData matData = new MaterialData(material, data);
                CompoundTag stack = new CompoundTag();
                stack.putInt("id", material.getId());
                stack.putShort("Damage", data);
                Dynamic<CompoundTag> converted = DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<CompoundTag>(NbtOps.INSTANCE, stack), -1, CraftMagicNumbers.INSTANCE.getDataVersion());
                String newId = converted.get("id").asString("");
                if (newId.equals("minecraft:spawn_egg")) {
                    newId = "minecraft:pig_spawn_egg";
                }
                if ((newMaterial = BuiltInRegistries.ITEM.getValue(Identifier.parse(newId))) == Items.AIR) continue;
                materialToItem.put(matData, newMaterial);
                if (itemToMaterial.containsKey(newMaterial)) continue;
                itemToMaterial.put(newMaterial, matData);
            }
            for (Map.Entry<Byte, Material> entry : SPAWN_EGGS.entrySet()) {
                MaterialData matData = new MaterialData(Material.LEGACY_MONSTER_EGG, entry.getKey());
                Item newMaterial = CraftMagicNumbers.getItem(entry.getValue());
                materialToItem.put(matData, newMaterial);
                itemToMaterial.put(newMaterial, matData);
            }
        }
    }
}

