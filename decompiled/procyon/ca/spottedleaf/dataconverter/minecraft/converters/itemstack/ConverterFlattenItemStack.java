// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.converters.itemstack;

import java.util.Iterator;
import java.util.Collection;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HashMap;
import com.mojang.logging.LogUtils;
import ca.spottedleaf.dataconverter.types.Types;
import java.util.Set;
import java.util.Map;
import org.slf4j.Logger;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;

public final class ConverterFlattenItemStack extends DataConverter<MapType, MapType>
{
    private static final Logger LOGGER;
    private static final Map<String, String> FLATTEN_MAP;
    private static final Set<String> IDS_REQUIRING_FLATTENING;
    private static final Set<String> ITEMS_WITH_DAMAGE;
    
    public ConverterFlattenItemStack() {
        super(1451, 4);
    }
    
    public static String flattenItem(final String oldName, final int data) {
        if (ConverterFlattenItemStack.IDS_REQUIRING_FLATTENING.contains(oldName)) {
            final String flattened = ConverterFlattenItemStack.FLATTEN_MAP.get(oldName + "." + data);
            return (flattened == null) ? ConverterFlattenItemStack.FLATTEN_MAP.get(oldName.concat(".0")) : flattened;
        }
        return null;
    }
    
    @Override
    public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
        final String id = data.getString("id");
        if (id == null) {
            return null;
        }
        final int damage = data.getInt("Damage");
        data.remove("Damage");
        if (ConverterFlattenItemStack.IDS_REQUIRING_FLATTENING.contains(id)) {
            String remap = ConverterFlattenItemStack.FLATTEN_MAP.get(id + "." + damage);
            if (remap == null) {
                remap = ConverterFlattenItemStack.FLATTEN_MAP.get(id.concat(".0"));
            }
            if (remap != null) {
                data.setString("id", remap);
            }
            else {
                ConverterFlattenItemStack.LOGGER.warn("Item '" + id + "' requires flattening but found no mapping for it! (ConverterFlattenItemStack)");
            }
        }
        if (damage != 0 && ConverterFlattenItemStack.ITEMS_WITH_DAMAGE.contains(id)) {
            MapType tag = data.getMap("tag");
            if (tag == null) {
                tag = Types.NBT.createEmptyMap();
                data.setMap("tag", tag);
            }
            tag.setInt("Damage", damage);
        }
        return null;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        (FLATTEN_MAP = new HashMap<String, String>()).put("minecraft:stone.0", "minecraft:stone");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone.1", "minecraft:granite");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone.2", "minecraft:polished_granite");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone.3", "minecraft:diorite");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone.4", "minecraft:polished_diorite");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone.5", "minecraft:andesite");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone.6", "minecraft:polished_andesite");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dirt.0", "minecraft:dirt");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dirt.1", "minecraft:coarse_dirt");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dirt.2", "minecraft:podzol");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:leaves.0", "minecraft:oak_leaves");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:leaves.1", "minecraft:spruce_leaves");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:leaves.2", "minecraft:birch_leaves");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:leaves.3", "minecraft:jungle_leaves");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:leaves2.0", "minecraft:acacia_leaves");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:leaves2.1", "minecraft:dark_oak_leaves");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:log.0", "minecraft:oak_log");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:log.1", "minecraft:spruce_log");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:log.2", "minecraft:birch_log");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:log.3", "minecraft:jungle_log");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:log2.0", "minecraft:acacia_log");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:log2.1", "minecraft:dark_oak_log");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:sapling.0", "minecraft:oak_sapling");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:sapling.1", "minecraft:spruce_sapling");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:sapling.2", "minecraft:birch_sapling");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:sapling.3", "minecraft:jungle_sapling");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:sapling.4", "minecraft:acacia_sapling");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:sapling.5", "minecraft:dark_oak_sapling");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:planks.0", "minecraft:oak_planks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:planks.1", "minecraft:spruce_planks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:planks.2", "minecraft:birch_planks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:planks.3", "minecraft:jungle_planks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:planks.4", "minecraft:acacia_planks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:planks.5", "minecraft:dark_oak_planks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:sand.0", "minecraft:sand");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:sand.1", "minecraft:red_sand");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:quartz_block.0", "minecraft:quartz_block");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:quartz_block.1", "minecraft:chiseled_quartz_block");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:quartz_block.2", "minecraft:quartz_pillar");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:anvil.0", "minecraft:anvil");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:anvil.1", "minecraft:chipped_anvil");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:anvil.2", "minecraft:damaged_anvil");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.0", "minecraft:white_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.1", "minecraft:orange_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.2", "minecraft:magenta_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.3", "minecraft:light_blue_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.4", "minecraft:yellow_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.5", "minecraft:lime_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.6", "minecraft:pink_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.7", "minecraft:gray_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.8", "minecraft:light_gray_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.9", "minecraft:cyan_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.10", "minecraft:purple_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.11", "minecraft:blue_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.12", "minecraft:brown_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.13", "minecraft:green_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.14", "minecraft:red_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wool.15", "minecraft:black_wool");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.0", "minecraft:white_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.1", "minecraft:orange_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.2", "minecraft:magenta_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.3", "minecraft:light_blue_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.4", "minecraft:yellow_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.5", "minecraft:lime_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.6", "minecraft:pink_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.7", "minecraft:gray_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.8", "minecraft:light_gray_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.9", "minecraft:cyan_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.10", "minecraft:purple_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.11", "minecraft:blue_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.12", "minecraft:brown_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.13", "minecraft:green_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.14", "minecraft:red_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:carpet.15", "minecraft:black_carpet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:hardened_clay.0", "minecraft:terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.0", "minecraft:white_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.1", "minecraft:orange_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.2", "minecraft:magenta_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.3", "minecraft:light_blue_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.4", "minecraft:yellow_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.5", "minecraft:lime_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.6", "minecraft:pink_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.7", "minecraft:gray_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.8", "minecraft:light_gray_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.9", "minecraft:cyan_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.10", "minecraft:purple_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.11", "minecraft:blue_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.12", "minecraft:brown_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.13", "minecraft:green_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.14", "minecraft:red_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_hardened_clay.15", "minecraft:black_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:silver_glazed_terracotta.0", "minecraft:light_gray_glazed_terracotta");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.0", "minecraft:white_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.1", "minecraft:orange_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.2", "minecraft:magenta_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.3", "minecraft:light_blue_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.4", "minecraft:yellow_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.5", "minecraft:lime_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.6", "minecraft:pink_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.7", "minecraft:gray_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.8", "minecraft:light_gray_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.9", "minecraft:cyan_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.10", "minecraft:purple_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.11", "minecraft:blue_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.12", "minecraft:brown_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.13", "minecraft:green_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.14", "minecraft:red_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass.15", "minecraft:black_stained_glass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.0", "minecraft:white_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.1", "minecraft:orange_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.2", "minecraft:magenta_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.3", "minecraft:light_blue_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.4", "minecraft:yellow_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.5", "minecraft:lime_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.6", "minecraft:pink_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.7", "minecraft:gray_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.8", "minecraft:light_gray_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.9", "minecraft:cyan_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.10", "minecraft:purple_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.11", "minecraft:blue_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.12", "minecraft:brown_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.13", "minecraft:green_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.14", "minecraft:red_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stained_glass_pane.15", "minecraft:black_stained_glass_pane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:prismarine.0", "minecraft:prismarine");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:prismarine.1", "minecraft:prismarine_bricks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:prismarine.2", "minecraft:dark_prismarine");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.0", "minecraft:white_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.1", "minecraft:orange_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.2", "minecraft:magenta_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.3", "minecraft:light_blue_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.4", "minecraft:yellow_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.5", "minecraft:lime_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.6", "minecraft:pink_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.7", "minecraft:gray_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.8", "minecraft:light_gray_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.9", "minecraft:cyan_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.10", "minecraft:purple_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.11", "minecraft:blue_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.12", "minecraft:brown_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.13", "minecraft:green_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.14", "minecraft:red_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete.15", "minecraft:black_concrete");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.0", "minecraft:white_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.1", "minecraft:orange_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.2", "minecraft:magenta_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.3", "minecraft:light_blue_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.4", "minecraft:yellow_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.5", "minecraft:lime_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.6", "minecraft:pink_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.7", "minecraft:gray_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.8", "minecraft:light_gray_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.9", "minecraft:cyan_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.10", "minecraft:purple_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.11", "minecraft:blue_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.12", "minecraft:brown_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.13", "minecraft:green_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.14", "minecraft:red_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:concrete_powder.15", "minecraft:black_concrete_powder");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:cobblestone_wall.0", "minecraft:cobblestone_wall");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:cobblestone_wall.1", "minecraft:mossy_cobblestone_wall");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:sandstone.0", "minecraft:sandstone");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:sandstone.1", "minecraft:chiseled_sandstone");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:sandstone.2", "minecraft:cut_sandstone");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:red_sandstone.0", "minecraft:red_sandstone");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:red_sandstone.1", "minecraft:chiseled_red_sandstone");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:red_sandstone.2", "minecraft:cut_red_sandstone");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stonebrick.0", "minecraft:stone_bricks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stonebrick.1", "minecraft:mossy_stone_bricks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stonebrick.2", "minecraft:cracked_stone_bricks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stonebrick.3", "minecraft:chiseled_stone_bricks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:monster_egg.0", "minecraft:infested_stone");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:monster_egg.1", "minecraft:infested_cobblestone");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:monster_egg.2", "minecraft:infested_stone_bricks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:monster_egg.3", "minecraft:infested_mossy_stone_bricks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:monster_egg.4", "minecraft:infested_cracked_stone_bricks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:monster_egg.5", "minecraft:infested_chiseled_stone_bricks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:yellow_flower.0", "minecraft:dandelion");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:red_flower.0", "minecraft:poppy");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:red_flower.1", "minecraft:blue_orchid");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:red_flower.2", "minecraft:allium");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:red_flower.3", "minecraft:azure_bluet");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:red_flower.4", "minecraft:red_tulip");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:red_flower.5", "minecraft:orange_tulip");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:red_flower.6", "minecraft:white_tulip");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:red_flower.7", "minecraft:pink_tulip");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:red_flower.8", "minecraft:oxeye_daisy");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:double_plant.0", "minecraft:sunflower");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:double_plant.1", "minecraft:lilac");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:double_plant.2", "minecraft:tall_grass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:double_plant.3", "minecraft:large_fern");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:double_plant.4", "minecraft:rose_bush");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:double_plant.5", "minecraft:peony");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:deadbush.0", "minecraft:dead_bush");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:tallgrass.0", "minecraft:dead_bush");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:tallgrass.1", "minecraft:grass");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:tallgrass.2", "minecraft:fern");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:sponge.0", "minecraft:sponge");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:sponge.1", "minecraft:wet_sponge");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:purpur_slab.0", "minecraft:purpur_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone_slab.0", "minecraft:stone_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone_slab.1", "minecraft:sandstone_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone_slab.2", "minecraft:petrified_oak_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone_slab.3", "minecraft:cobblestone_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone_slab.4", "minecraft:brick_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone_slab.5", "minecraft:stone_brick_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone_slab.6", "minecraft:nether_brick_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone_slab.7", "minecraft:quartz_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone_slab2.0", "minecraft:red_sandstone_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wooden_slab.0", "minecraft:oak_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wooden_slab.1", "minecraft:spruce_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wooden_slab.2", "minecraft:birch_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wooden_slab.3", "minecraft:jungle_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wooden_slab.4", "minecraft:acacia_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wooden_slab.5", "minecraft:dark_oak_slab");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:coal.0", "minecraft:coal");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:coal.1", "minecraft:charcoal");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:fish.0", "minecraft:cod");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:fish.1", "minecraft:salmon");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:fish.2", "minecraft:clownfish");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:fish.3", "minecraft:pufferfish");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:cooked_fish.0", "minecraft:cooked_cod");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:cooked_fish.1", "minecraft:cooked_salmon");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:skull.0", "minecraft:skeleton_skull");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:skull.1", "minecraft:wither_skeleton_skull");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:skull.2", "minecraft:zombie_head");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:skull.3", "minecraft:player_head");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:skull.4", "minecraft:creeper_head");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:skull.5", "minecraft:dragon_head");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:golden_apple.0", "minecraft:golden_apple");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:golden_apple.1", "minecraft:enchanted_golden_apple");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:fireworks.0", "minecraft:firework_rocket");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:firework_charge.0", "minecraft:firework_star");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.0", "minecraft:ink_sac");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.1", "minecraft:rose_red");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.2", "minecraft:cactus_green");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.3", "minecraft:cocoa_beans");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.4", "minecraft:lapis_lazuli");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.5", "minecraft:purple_dye");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.6", "minecraft:cyan_dye");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.7", "minecraft:light_gray_dye");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.8", "minecraft:gray_dye");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.9", "minecraft:pink_dye");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.10", "minecraft:lime_dye");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.11", "minecraft:dandelion_yellow");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.12", "minecraft:light_blue_dye");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.13", "minecraft:magenta_dye");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.14", "minecraft:orange_dye");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:dye.15", "minecraft:bone_meal");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:silver_shulker_box.0", "minecraft:light_gray_shulker_box");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:fence.0", "minecraft:oak_fence");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:fence_gate.0", "minecraft:oak_fence_gate");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wooden_door.0", "minecraft:oak_door");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:boat.0", "minecraft:oak_boat");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:lit_pumpkin.0", "minecraft:jack_o_lantern");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:pumpkin.0", "minecraft:carved_pumpkin");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:trapdoor.0", "minecraft:oak_trapdoor");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:nether_brick.0", "minecraft:nether_bricks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:red_nether_brick.0", "minecraft:red_nether_bricks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:netherbrick.0", "minecraft:nether_brick");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wooden_button.0", "minecraft:oak_button");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:wooden_pressure_plate.0", "minecraft:oak_pressure_plate");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:noteblock.0", "minecraft:note_block");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.0", "minecraft:white_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.1", "minecraft:orange_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.2", "minecraft:magenta_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.3", "minecraft:light_blue_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.4", "minecraft:yellow_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.5", "minecraft:lime_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.6", "minecraft:pink_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.7", "minecraft:gray_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.8", "minecraft:light_gray_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.9", "minecraft:cyan_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.10", "minecraft:purple_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.11", "minecraft:blue_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.12", "minecraft:brown_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.13", "minecraft:green_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.14", "minecraft:red_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:bed.15", "minecraft:black_bed");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.15", "minecraft:white_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.14", "minecraft:orange_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.13", "minecraft:magenta_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.12", "minecraft:light_blue_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.11", "minecraft:yellow_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.10", "minecraft:lime_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.9", "minecraft:pink_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.8", "minecraft:gray_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.7", "minecraft:light_gray_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.6", "minecraft:cyan_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.5", "minecraft:purple_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.4", "minecraft:blue_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.3", "minecraft:brown_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.2", "minecraft:green_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.1", "minecraft:red_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:banner.0", "minecraft:black_banner");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:grass.0", "minecraft:grass_block");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:brick_block.0", "minecraft:bricks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:end_bricks.0", "minecraft:end_stone_bricks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:golden_rail.0", "minecraft:powered_rail");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:magma.0", "minecraft:magma_block");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:quartz_ore.0", "minecraft:nether_quartz_ore");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:reeds.0", "minecraft:sugar_cane");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:slime.0", "minecraft:slime_block");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:stone_stairs.0", "minecraft:cobblestone_stairs");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:waterlily.0", "minecraft:lily_pad");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:web.0", "minecraft:cobweb");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:snow.0", "minecraft:snow_block");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:snow_layer.0", "minecraft:snow");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:record_11.0", "minecraft:music_disc_11");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:record_13.0", "minecraft:music_disc_13");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:record_blocks.0", "minecraft:music_disc_blocks");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:record_cat.0", "minecraft:music_disc_cat");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:record_chirp.0", "minecraft:music_disc_chirp");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:record_far.0", "minecraft:music_disc_far");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:record_mall.0", "minecraft:music_disc_mall");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:record_mellohi.0", "minecraft:music_disc_mellohi");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:record_stal.0", "minecraft:music_disc_stal");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:record_strad.0", "minecraft:music_disc_strad");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:record_wait.0", "minecraft:music_disc_wait");
        ConverterFlattenItemStack.FLATTEN_MAP.put("minecraft:record_ward.0", "minecraft:music_disc_ward");
        IDS_REQUIRING_FLATTENING = new HashSet<String>();
        for (final String key : ConverterFlattenItemStack.FLATTEN_MAP.keySet()) {
            ConverterFlattenItemStack.IDS_REQUIRING_FLATTENING.add(key.substring(0, key.indexOf(46)));
        }
        ITEMS_WITH_DAMAGE = new HashSet<String>(Arrays.asList("minecraft:bow", "minecraft:carrot_on_a_stick", "minecraft:chainmail_boots", "minecraft:chainmail_chestplate", "minecraft:chainmail_helmet", "minecraft:chainmail_leggings", "minecraft:diamond_axe", "minecraft:diamond_boots", "minecraft:diamond_chestplate", "minecraft:diamond_helmet", "minecraft:diamond_hoe", "minecraft:diamond_leggings", "minecraft:diamond_pickaxe", "minecraft:diamond_shovel", "minecraft:diamond_sword", "minecraft:elytra", "minecraft:fishing_rod", "minecraft:flint_and_steel", "minecraft:golden_axe", "minecraft:golden_boots", "minecraft:golden_chestplate", "minecraft:golden_helmet", "minecraft:golden_hoe", "minecraft:golden_leggings", "minecraft:golden_pickaxe", "minecraft:golden_shovel", "minecraft:golden_sword", "minecraft:iron_axe", "minecraft:iron_boots", "minecraft:iron_chestplate", "minecraft:iron_helmet", "minecraft:iron_hoe", "minecraft:iron_leggings", "minecraft:iron_pickaxe", "minecraft:iron_shovel", "minecraft:iron_sword", "minecraft:leather_boots", "minecraft:leather_chestplate", "minecraft:leather_helmet", "minecraft:leather_leggings", "minecraft:shears", "minecraft:shield", "minecraft:stone_axe", "minecraft:stone_hoe", "minecraft:stone_pickaxe", "minecraft:stone_shovel", "minecraft:stone_sword", "minecraft:wooden_axe", "minecraft:wooden_hoe", "minecraft:wooden_pickaxe", "minecraft:wooden_shovel", "minecraft:wooden_sword"));
    }
}
