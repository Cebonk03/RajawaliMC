// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.legacy;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.Iterator;
import java.util.Optional;
import net.minecraft.world.level.block.state.StateDefinition;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.datafix.fixes.ItemIdFix;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.BlockStateData;
import net.minecraft.server.Bootstrap;
import net.minecraft.SharedConstants;
import org.bukkit.entity.EntityType;
import net.minecraft.server.MinecraftServer;
import java.util.Collection;
import java.util.HashSet;
import java.util.HashMap;
import com.mojang.logging.LogUtils;
import java.util.Arrays;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.Item;
import org.bukkit.material.MaterialData;
import java.util.Set;
import org.bukkit.Material;
import java.util.Map;
import org.slf4j.Logger;

@Deprecated
public final class CraftLegacy
{
    private static final Logger LOGGER;
    private static final Map<Byte, Material> SPAWN_EGGS;
    private static final Set<String> whitelistedStates;
    private static final Map<MaterialData, Item> materialToItem;
    private static final Map<Item, MaterialData> itemToMaterial;
    private static final Map<MaterialData, BlockState> materialToData;
    private static final Map<BlockState, MaterialData> dataToMaterial;
    private static final Map<MaterialData, Block> materialToBlock;
    private static final Map<Block, MaterialData> blockToMaterial;
    
    private CraftLegacy() {
    }
    
    public static Material toLegacy(final Material material) {
        if (material == null || material.isLegacy()) {
            return material;
        }
        return toLegacyData(material).getItemType();
    }
    
    public static MaterialData toLegacyData(final Material material) {
        return toLegacyData(material, false);
    }
    
    public static MaterialData toLegacyData(final Material material, final boolean itemPriority) {
        Preconditions.checkArgument(!material.isLegacy(), (Object)"toLegacy on legacy Material");
        MaterialData mappedData = null;
        if (itemPriority) {
            final Item item = CraftMagicNumbers.getItem(material);
            mappedData = CraftLegacy.itemToMaterial.get(item);
        }
        if (mappedData == null && material.isBlock()) {
            final Block block = CraftMagicNumbers.getBlock(material);
            final BlockState state = block.defaultBlockState();
            mappedData = CraftLegacy.dataToMaterial.get(state);
            if (mappedData == null) {
                mappedData = CraftLegacy.blockToMaterial.get(block);
                if (mappedData == null) {
                    mappedData = CraftLegacy.itemToMaterial.get(block.asItem());
                }
            }
        }
        else if (!itemPriority) {
            final Item item = CraftMagicNumbers.getItem(material);
            mappedData = CraftLegacy.itemToMaterial.get(item);
        }
        return (mappedData == null) ? new MaterialData(Material.LEGACY_AIR) : mappedData;
    }
    
    public static BlockState fromLegacyData(final Material material, final byte data) {
        Preconditions.checkArgument(material.isLegacy(), (Object)"fromLegacyData on modern Material");
        final MaterialData materialData = new MaterialData(material, data);
        final BlockState converted = CraftLegacy.materialToData.get(materialData);
        if (converted != null) {
            return converted;
        }
        final Block convertedBlock = CraftLegacy.materialToBlock.get(materialData);
        if (convertedBlock != null) {
            return convertedBlock.defaultBlockState();
        }
        return Blocks.AIR.defaultBlockState();
    }
    
    public static Item fromLegacyData(final Material material, final short data) {
        Preconditions.checkArgument(material.isLegacy(), (Object)"fromLegacyData on modern Material. Did you forget to define a modern (1.13+) api-version in your plugin.yml?");
        final MaterialData materialData = new MaterialData(material, (byte)data);
        final Item convertedItem = CraftLegacy.materialToItem.get(materialData);
        if (convertedItem != null) {
            return convertedItem;
        }
        if (material.isBlock()) {
            final BlockState converted = CraftLegacy.materialToData.get(materialData);
            if (converted != null) {
                return converted.getBlock().asItem();
            }
            final Block convertedBlock = CraftLegacy.materialToBlock.get(materialData);
            if (convertedBlock != null) {
                return convertedBlock.asItem();
            }
        }
        return Items.AIR;
    }
    
    public static byte toLegacyData(final BlockState state) {
        return toLegacy(state).getData();
    }
    
    public static Material toLegacyMaterial(final BlockState state) {
        return toLegacy(state).getItemType();
    }
    
    public static MaterialData toLegacy(final BlockState state) {
        MaterialData mappedData = CraftLegacy.dataToMaterial.get(state);
        if (mappedData == null) {
            mappedData = CraftLegacy.blockToMaterial.get(state.getBlock());
        }
        return (mappedData == null) ? new MaterialData(Material.LEGACY_AIR) : mappedData;
    }
    
    public static Material fromLegacy(final Material material) {
        if (material == null || !material.isLegacy()) {
            return material;
        }
        return fromLegacy(new MaterialData(material));
    }
    
    public static Material fromLegacy(final MaterialData materialData) {
        return fromLegacy(materialData, false);
    }
    
    public static Material fromLegacy(final MaterialData materialData, final boolean itemPriority) {
        final Material material = materialData.getItemType();
        if (material == null || !material.isLegacy()) {
            return material;
        }
        Material mappedData = null;
        if (itemPriority) {
            final Item item = CraftLegacy.materialToItem.get(materialData);
            if (item != null) {
                mappedData = CraftMagicNumbers.getMaterial(item);
            }
        }
        if (mappedData == null) {
            final BlockState iblock = CraftLegacy.materialToData.get(materialData);
            if (iblock != null) {
                mappedData = CraftMagicNumbers.getMaterial(iblock.getBlock());
            }
            if (mappedData == null) {
                final Block block = CraftLegacy.materialToBlock.get(materialData);
                if (block != null) {
                    mappedData = CraftMagicNumbers.getMaterial(block);
                }
            }
        }
        if (!itemPriority && mappedData == null) {
            final Item item = CraftLegacy.materialToItem.get(materialData);
            if (item != null) {
                mappedData = CraftMagicNumbers.getMaterial(item);
            }
        }
        return (mappedData == null) ? Material.AIR : mappedData;
    }
    
    public static Material[] values() {
        final Material[] values = Material.values();
        return Arrays.copyOfRange(values, Material.LEGACY_AIR.ordinal(), values.length);
    }
    
    public static Material valueOf(final String name) {
        return name.startsWith("LEGACY_") ? Material.valueOf(name) : Material.valueOf("LEGACY_" + name);
    }
    
    public static Material getMaterial(final String name) {
        return name.startsWith("LEGACY_") ? Material.getMaterial(name) : Material.getMaterial("LEGACY_" + name);
    }
    
    public static Material matchMaterial(final String name) {
        return name.startsWith("LEGACY_") ? Material.matchMaterial(name) : Material.matchMaterial("LEGACY_" + name);
    }
    
    public static int ordinal(final Material material) {
        Preconditions.checkArgument(material.isLegacy(), (Object)"ordinal on modern Material");
        return material.ordinal() - Material.LEGACY_AIR.ordinal();
    }
    
    public static String name(final Material material) {
        return material.name().substring("LEGACY_".length());
    }
    
    public static String toString(final Material material) {
        return name(material);
    }
    
    public static void init() {
    }
    
    private static boolean isBlock(final Material material) {
        return 0 <= material.getId() && material.getId() < 256;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        SPAWN_EGGS = new HashMap<Byte, Material>();
        whitelistedStates = new HashSet<String>(Arrays.asList("explode", "check_decay", "decayable", "facing"));
        materialToItem = new HashMap<MaterialData, Item>(16384);
        itemToMaterial = new HashMap<Item, MaterialData>(1024);
        materialToData = new HashMap<MaterialData, BlockState>(4096);
        dataToMaterial = new HashMap<BlockState, MaterialData>(4096);
        materialToBlock = new HashMap<MaterialData, Block>(4096);
        blockToMaterial = new HashMap<Block, MaterialData>(1024);
        CraftLegacy.LOGGER.warn("Initializing Legacy Material Support. Unless you have legacy plugins and/or data this is a bug!");
        if (MinecraftServer.getServer() != null && MinecraftServer.getServer().isDebugging()) {
            new Exception().printStackTrace();
        }
        CraftLegacy.SPAWN_EGGS.put((Byte)0, Material.PIG_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.BAT.getTypeId(), Material.BAT_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.BLAZE.getTypeId(), Material.BLAZE_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.CAVE_SPIDER.getTypeId(), Material.CAVE_SPIDER_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.CHICKEN.getTypeId(), Material.CHICKEN_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.COD.getTypeId(), Material.COD_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.COW.getTypeId(), Material.COW_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.CREEPER.getTypeId(), Material.CREEPER_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.DOLPHIN.getTypeId(), Material.DOLPHIN_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.DONKEY.getTypeId(), Material.DONKEY_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.ELDER_GUARDIAN.getTypeId(), Material.ELDER_GUARDIAN_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.ENDERMAN.getTypeId(), Material.ENDERMAN_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.ENDERMITE.getTypeId(), Material.ENDERMITE_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.EVOKER.getTypeId(), Material.EVOKER_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.GHAST.getTypeId(), Material.GHAST_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.GUARDIAN.getTypeId(), Material.GUARDIAN_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.HORSE.getTypeId(), Material.HORSE_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.HUSK.getTypeId(), Material.HUSK_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.LLAMA.getTypeId(), Material.LLAMA_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.MAGMA_CUBE.getTypeId(), Material.MAGMA_CUBE_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.MOOSHROOM.getTypeId(), Material.MOOSHROOM_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.MULE.getTypeId(), Material.MULE_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.OCELOT.getTypeId(), Material.OCELOT_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.PARROT.getTypeId(), Material.PARROT_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.PIG.getTypeId(), Material.PIG_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.PHANTOM.getTypeId(), Material.PHANTOM_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.POLAR_BEAR.getTypeId(), Material.POLAR_BEAR_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.PUFFERFISH.getTypeId(), Material.PUFFERFISH_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.RABBIT.getTypeId(), Material.RABBIT_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.SALMON.getTypeId(), Material.SALMON_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.SHEEP.getTypeId(), Material.SHEEP_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.SHULKER.getTypeId(), Material.SHULKER_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.SILVERFISH.getTypeId(), Material.SILVERFISH_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.SKELETON.getTypeId(), Material.SKELETON_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.SKELETON_HORSE.getTypeId(), Material.SKELETON_HORSE_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.SLIME.getTypeId(), Material.SLIME_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.SPIDER.getTypeId(), Material.SPIDER_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.SQUID.getTypeId(), Material.SQUID_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.STRAY.getTypeId(), Material.STRAY_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.TROPICAL_FISH.getTypeId(), Material.TROPICAL_FISH_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.TURTLE.getTypeId(), Material.TURTLE_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.VEX.getTypeId(), Material.VEX_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.VILLAGER.getTypeId(), Material.VILLAGER_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.VINDICATOR.getTypeId(), Material.VINDICATOR_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.WITCH.getTypeId(), Material.WITCH_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.WITHER_SKELETON.getTypeId(), Material.WITHER_SKELETON_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.WOLF.getTypeId(), Material.WOLF_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.ZOMBIE.getTypeId(), Material.ZOMBIE_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.ZOMBIE_HORSE.getTypeId(), Material.ZOMBIE_HORSE_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.ZOMBIFIED_PIGLIN.getTypeId(), Material.ZOMBIFIED_PIGLIN_SPAWN_EGG);
        CraftLegacy.SPAWN_EGGS.put((byte)EntityType.ZOMBIE_VILLAGER.getTypeId(), Material.ZOMBIE_VILLAGER_SPAWN_EGG);
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        for (final Material material : Material.values()) {
            if (material.isLegacy()) {
                if (isBlock(material)) {
                    for (byte data = 0; data < 16; ++data) {
                        final MaterialData matData = new MaterialData(material, data);
                        Dynamic blockTag = BlockStateData.getTag(material.getId() << 4 | data);
                        blockTag = DataFixers.getDataFixer().update(References.BLOCK_STATE, (Dynamic<Object>)blockTag, 100, CraftMagicNumbers.INSTANCE.getDataVersion());
                        if (!blockTag.get("Name").asString("").contains("%%FILTER_ME%%")) {
                            final String name = blockTag.get("Name").asString("");
                            final Block block = BuiltInRegistries.BLOCK.getValue(Identifier.parse(name));
                            if (block != null) {
                                BlockState blockData = block.defaultBlockState();
                                final StateDefinition states = block.getStateDefinition();
                                final Optional<CompoundTag> propMap = blockTag.getElement("Properties").result();
                                if (propMap.isPresent()) {
                                    final CompoundTag properties = propMap.get();
                                    for (final String dataKey : properties.keySet()) {
                                        final Property state = states.getProperty(dataKey);
                                        if (state == null) {
                                            Preconditions.checkArgument(CraftLegacy.whitelistedStates.contains(dataKey), "No state for %s", dataKey);
                                        }
                                        else {
                                            Preconditions.checkState(properties.getString(dataKey).isPresent(), (Object)"Empty data string");
                                            final Optional opt = state.getValue(properties.getStringOr(dataKey, ""));
                                            Preconditions.checkArgument(opt.isPresent(), "No state value %s for %s", properties.getString(dataKey), dataKey);
                                            blockData = ((StateHolder<O, BlockState>)blockData).setValue((Property<Comparable>)state, (Comparable)opt.get());
                                        }
                                    }
                                }
                                if (block != Blocks.AIR) {
                                    CraftLegacy.materialToData.put(matData, blockData);
                                    if (!CraftLegacy.dataToMaterial.containsKey(blockData)) {
                                        CraftLegacy.dataToMaterial.put(blockData, matData);
                                    }
                                    CraftLegacy.materialToBlock.put(matData, block);
                                    if (!CraftLegacy.blockToMaterial.containsKey(block)) {
                                        CraftLegacy.blockToMaterial.put(block, matData);
                                    }
                                }
                            }
                        }
                    }
                }
                int maxData = switch (material) {
                    case LEGACY_WOOD_AXE,  LEGACY_WOOD_HOE,  LEGACY_WOOD_PICKAXE,  
                         LEGACY_WOOD_SPADE,  LEGACY_WOOD_SWORD,  
                         LEGACY_STONE_AXE,  LEGACY_STONE_HOE,  LEGACY_STONE_PICKAXE,  
                         LEGACY_STONE_SPADE,  LEGACY_STONE_SWORD,  
                         LEGACY_IRON_AXE,  LEGACY_IRON_HOE,  LEGACY_IRON_PICKAXE,  
                         LEGACY_IRON_SPADE,  LEGACY_IRON_SWORD,  
                         LEGACY_GOLD_AXE,  LEGACY_GOLD_HOE,  LEGACY_GOLD_PICKAXE,  
                         LEGACY_GOLD_SPADE,  LEGACY_GOLD_SWORD,  
                         LEGACY_DIAMOND_AXE,  LEGACY_DIAMOND_HOE,  
                         LEGACY_DIAMOND_PICKAXE,  LEGACY_DIAMOND_SPADE,  
                         LEGACY_DIAMOND_SWORD,  LEGACY_LEATHER_HELMET,  
                         LEGACY_LEATHER_CHESTPLATE,  LEGACY_LEATHER_LEGGINGS,  
                         LEGACY_LEATHER_BOOTS,  LEGACY_CHAINMAIL_HELMET,  
                         LEGACY_CHAINMAIL_CHESTPLATE,  LEGACY_CHAINMAIL_LEGGINGS,  
                         LEGACY_CHAINMAIL_BOOTS,  LEGACY_IRON_HELMET,  
                         LEGACY_IRON_CHESTPLATE,  LEGACY_IRON_LEGGINGS,  
                         LEGACY_IRON_BOOTS,  LEGACY_GOLD_HELMET,  
                         LEGACY_GOLD_CHESTPLATE,  LEGACY_GOLD_LEGGINGS,  
                         LEGACY_GOLD_BOOTS,  LEGACY_DIAMOND_HELMET,  
                         LEGACY_DIAMOND_CHESTPLATE,  LEGACY_DIAMOND_LEGGINGS,  
                         LEGACY_DIAMOND_BOOTS,  LEGACY_FISHING_ROD,  
                         LEGACY_CARROT_STICK,  LEGACY_BOW,  LEGACY_SHEARS,  
                         LEGACY_FLINT_AND_STEEL,  LEGACY_SHIELD,  
                         LEGACY_ELYTRA -> 1;
                    default -> 16;
                };
                if (material == Material.LEGACY_MONSTER_EGG) {
                    maxData = 121;
                }
                for (byte data2 = 0; data2 < maxData; ++data2) {
                    if (material != Material.LEGACY_MONSTER_EGG) {
                        if (ItemIdFix.getItem(material.getId()) != null) {
                            final MaterialData matData2 = new MaterialData(material, data2);
                            final CompoundTag stack = new CompoundTag();
                            stack.putInt("id", material.getId());
                            stack.putShort("Damage", data2);
                            final Dynamic<Tag> converted = DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<Tag>(NbtOps.INSTANCE, stack), -1, CraftMagicNumbers.INSTANCE.getDataVersion());
                            String newId = converted.get("id").asString("");
                            if (newId.equals("minecraft:spawn_egg")) {
                                newId = "minecraft:pig_spawn_egg";
                            }
                            final Item newMaterial = BuiltInRegistries.ITEM.getValue(Identifier.parse(newId));
                            if (newMaterial != Items.AIR) {
                                CraftLegacy.materialToItem.put(matData2, newMaterial);
                                if (!CraftLegacy.itemToMaterial.containsKey(newMaterial)) {
                                    CraftLegacy.itemToMaterial.put(newMaterial, matData2);
                                }
                            }
                        }
                    }
                }
                for (final Map.Entry<Byte, Material> entry : CraftLegacy.SPAWN_EGGS.entrySet()) {
                    final MaterialData matData3 = new MaterialData(Material.LEGACY_MONSTER_EGG, entry.getKey());
                    final Item newMaterial2 = CraftMagicNumbers.getItem(entry.getValue());
                    CraftLegacy.materialToItem.put(matData3, newMaterial2);
                    CraftLegacy.itemToMaterial.put(newMaterial2, matData3);
                }
            }
        }
    }
}
