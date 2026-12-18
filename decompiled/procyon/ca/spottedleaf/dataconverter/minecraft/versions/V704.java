// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.Collection;
import java.util.HashSet;
import java.util.Arrays;
import java.util.HashMap;
import com.mojang.logging.LogUtils;
import java.util.Iterator;
import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;
import ca.spottedleaf.dataconverter.minecraft.hooks.DataHookEnforceNamespacedID;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import java.util.Set;
import ca.spottedleaf.dataconverter.util.Long2ObjectArraySortedMap;
import java.util.Map;
import org.slf4j.Logger;

public final class V704
{
    private static final Logger LOGGER;
    private static final int VERSION = 704;
    public static final Map<String, String> ITEM_ID_TO_TILE_ENTITY_ID;
    private static final Map<String, Long2ObjectArraySortedMap<String>> ITEM_ID_TO_ENTITY_ID;
    private static final Map<String, String> TILE_ID_UPDATE;
    private static final Set<String> IGNORE_ABSENT_WALKERS;
    
    private static Long2ObjectArraySortedMap<String> makeSingle(final int k1, final String v1) {
        final Long2ObjectArraySortedMap<String> ret = new Long2ObjectArraySortedMap<String>();
        ret.put(DataConverter.encodeVersions(k1, 0), v1);
        return ret;
    }
    
    private static Long2ObjectArraySortedMap<String> makeDouble(final int k1, final String v1, final int k2, final String v2) {
        final Long2ObjectArraySortedMap<String> ret = new Long2ObjectArraySortedMap<String>();
        ret.put(DataConverter.encodeVersions(k1, 0), v1);
        ret.put(DataConverter.encodeVersions(k2, 0), v2);
        return ret;
    }
    
    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addStructureConverter(new DataConverter<MapType, MapType>(704) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String id = data.getString("id");
                if (id == null) {
                    return null;
                }
                data.setString("id", V704.TILE_ID_UPDATE.getOrDefault(id, id));
                return null;
            }
        });
        for (Map.Entry<String, String> entry : V704.TILE_ID_UPDATE.entrySet()) {
            final String oldId = entry.getKey();
            final String newId = entry.getValue();
            if (!MCTypeRegistry.TILE_ENTITY.hasWalkers(oldId) && !V704.IGNORE_ABSENT_WALKERS.contains(oldId)) {
                V704.LOGGER.error("(V704) Failed to find walkers for " + oldId);
            }
            MCTypeRegistry.TILE_ENTITY.copyWalkers(704, oldId, newId);
        }
        MCTypeRegistry.ITEM_STACK.addStructureWalker(704, (data, fromVersion, toVersion) -> {
            WalkerUtils.convert(MCTypeRegistry.ITEM_NAME, data, "id", fromVersion, toVersion);
            final MapType tag = data.getMap("tag");
            if (tag == null) {
                return null;
            }
            else {
                final String itemId = data.getString("id");
                WalkerUtils.convertList(MCTypeRegistry.ITEM_STACK, tag, "Items", fromVersion, toVersion);
                WalkerUtils.convertList(MCTypeRegistry.ITEM_STACK, tag, "ChargedProjectiles", fromVersion, toVersion);
                if ("minecraft:written_book".equals(itemId)) {
                    WalkerUtils.convertList(MCTypeRegistry.TEXT_COMPONENT, tag, "pages", fromVersion, toVersion);
                    WalkerUtils.convertList(MCTypeRegistry.TEXT_COMPONENT, tag, "filtered_pages", fromVersion, toVersion);
                }
                if (toVersion >= DataConverter.encodeVersions(1458, 0)) {
                    final MapType display = tag.getMap("display");
                    if (display != null) {
                        WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, display, "Name", fromVersion, toVersion);
                        if (toVersion >= DataConverter.encodeVersions(1803, 0)) {
                            WalkerUtils.convertList(MCTypeRegistry.TEXT_COMPONENT, display, "Lore", fromVersion, toVersion);
                        }
                    }
                }
                final MapType entityTag = tag.getMap("EntityTag");
                if (entityTag != null) {
                    String entityId;
                    if (itemId != null && itemId.contains("_spawn_egg")) {
                        entityId = itemId.substring(0, itemId.indexOf("_spawn_egg"));
                    }
                    else {
                        final Long2ObjectArraySortedMap<String> mappingByVersion = V704.ITEM_ID_TO_ENTITY_ID.get(itemId);
                        final String mapped = (mappingByVersion == null) ? null : mappingByVersion.getFloor(fromVersion);
                        entityId = ((mapped == null) ? entityTag.getString("id") : mapped);
                    }
                    if (entityId == null) {
                        if (!"minecraft:air".equals(itemId)) {
                            V704.LOGGER.warn("Unable to resolve Entity for ItemStack (V704): " + itemId);
                        }
                    }
                    else if (!entityTag.hasKey("id", ObjectType.STRING)) {
                        entityTag.setString("id", entityId);
                    }
                    final MapType replace = MCTypeRegistry.ENTITY.convert(entityTag, fromVersion, toVersion);
                    if (replace != null) {
                        final MapType entityTag2 = replace;
                        tag.setMap("EntityTag", entityTag2);
                    }
                }
                final MapType blockEntityTag = tag.getMap("BlockEntityTag");
                if (blockEntityTag != null) {
                    String entityId2;
                    if (fromVersion < DataConverter.encodeVersions(3438, 0) && "minecraft:suspicious_sand".equals(itemId)) {
                        entityId2 = "minecraft:suspicious_sand";
                    }
                    else {
                        entityId2 = V704.ITEM_ID_TO_TILE_ENTITY_ID.get(itemId);
                    }
                    if (entityId2 == null) {
                        if (!"minecraft:air".equals(itemId)) {
                            V704.LOGGER.warn("Unable to resolve BlockEntity for ItemStack (V704): " + itemId);
                        }
                    }
                    else if (!blockEntityTag.hasKey("id", ObjectType.STRING)) {
                        blockEntityTag.setString("id", entityId2);
                    }
                    final MapType replace2 = MCTypeRegistry.TILE_ENTITY.convert(blockEntityTag, fromVersion, toVersion);
                    if (replace2 != null) {
                        final MapType blockEntityTag2 = replace2;
                        tag.setMap("BlockEntityTag", blockEntityTag2);
                    }
                }
                WalkerUtils.convertList(MCTypeRegistry.BLOCK_NAME, tag, "CanDestroy", fromVersion, toVersion);
                WalkerUtils.convertList(MCTypeRegistry.BLOCK_NAME, tag, "CanPlaceOn", fromVersion, toVersion);
                return null;
            }
        });
        MCTypeRegistry.TILE_ENTITY.addStructureHook(704, new DataHookEnforceNamespacedID());
    }
    
    private V704() {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        (ITEM_ID_TO_TILE_ENTITY_ID = new HashMap<String, String>() {
            @Override
            public String put(final String key, final String value) {
                if (this.containsKey(key)) {
                    V704.LOGGER.error("Duplicate item id to tile key: " + key);
                    throw new RuntimeException();
                }
                return super.put(key, value);
            }
        }).put("minecraft:furnace", "minecraft:furnace");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:lit_furnace", "minecraft:furnace");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:chest", "minecraft:chest");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:trapped_chest", "minecraft:chest");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:ender_chest", "minecraft:ender_chest");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:jukebox", "minecraft:jukebox");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:dispenser", "minecraft:dispenser");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:dropper", "minecraft:dropper");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:mob_spawner", "minecraft:mob_spawner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:spawner", "minecraft:mob_spawner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:noteblock", "minecraft:noteblock");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:brewing_stand", "minecraft:brewing_stand");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:enhanting_table", "minecraft:enchanting_table");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:command_block", "minecraft:command_block");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:beacon", "minecraft:beacon");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:skull", "minecraft:skull");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:daylight_detector", "minecraft:daylight_detector");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:hopper", "minecraft:hopper");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:flower_pot", "minecraft:flower_pot");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:repeating_command_block", "minecraft:command_block");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:chain_command_block", "minecraft:command_block");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:white_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:orange_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:magenta_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:light_blue_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:yellow_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:lime_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:pink_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:gray_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:silver_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:cyan_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:purple_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:blue_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:brown_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:green_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:red_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:black_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:light_gray_shulker_box", "minecraft:shulker_box");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:white_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:orange_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:magenta_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:light_blue_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:yellow_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:lime_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:pink_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:gray_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:silver_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:cyan_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:purple_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:blue_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:brown_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:green_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:red_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:black_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:standing_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:wall_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:piston_head", "minecraft:piston");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:daylight_detector_inverted", "minecraft:daylight_detector");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:unpowered_comparator", "minecraft:comparator");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:powered_comparator", "minecraft:comparator");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:wall_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:standing_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:structure_block", "minecraft:structure_block");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:end_portal", "minecraft:end_portal");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:end_gateway", "minecraft:end_gateway");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:shield", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:white_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:orange_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:magenta_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:light_blue_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:yellow_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:lime_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:pink_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:gray_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:silver_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:cyan_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:purple_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:blue_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:brown_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:green_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:red_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:black_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:oak_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:spruce_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:birch_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:jungle_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:acacia_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:dark_oak_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:crimson_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:warped_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:skeleton_skull", "minecraft:skull");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:wither_skeleton_skull", "minecraft:skull");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:zombie_head", "minecraft:skull");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:player_head", "minecraft:skull");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:creeper_head", "minecraft:skull");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:dragon_head", "minecraft:skull");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:barrel", "minecraft:barrel");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:conduit", "minecraft:conduit");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:smoker", "minecraft:smoker");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:blast_furnace", "minecraft:blast_furnace");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:lectern", "minecraft:lectern");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:bell", "minecraft:bell");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:jigsaw", "minecraft:jigsaw");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:campfire", "minecraft:campfire");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:bee_nest", "minecraft:beehive");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:beehive", "minecraft:beehive");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:sculk_sensor", "minecraft:sculk_sensor");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:decorated_pot", "minecraft:decorated_pot");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:crafter", "minecraft:crafter");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:enchanting_table", "minecraft:enchanting_table");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:comparator", "minecraft:comparator");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:light_gray_bed", "minecraft:bed");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:light_gray_banner", "minecraft:banner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:soul_campfire", "minecraft:campfire");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:sculk_catalyst", "minecraft:sculk_catalyst");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:mangrove_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:sculk_shrieker", "minecraft:sculk_shrieker");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:chiseled_bookshelf", "minecraft:chiseled_bookshelf");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:bamboo_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:oak_hanging_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:spruce_hanging_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:birch_hanging_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:jungle_hanging_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:acacia_hanging_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:dark_oak_hanging_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:mangrove_hanging_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:bamboo_hanging_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:crimson_hanging_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:warped_hanging_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:piglin_head", "minecraft:skull");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:suspicious_sand", "minecraft:brushable_block");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:cherry_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:cherry_hanging_sign", "minecraft:sign");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:suspicious_gravel", "minecraft:brushable_block");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:calibrated_sculk_sensor", "minecraft:calibrated_sculk_sensor");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:trial_spawner", "minecraft:trial_spawner");
        V704.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:vault", "minecraft:vault");
        (ITEM_ID_TO_ENTITY_ID = new HashMap<String, Long2ObjectArraySortedMap<String>>()).put("minecraft:armor_stand", makeDouble(99, "ArmorStand", 705, "minecraft:armor_stand"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:painting", makeDouble(99, "Painting", 705, "minecraft:painting"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:boat", makeDouble(99, "Boat", 705, "minecraft:boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:oak_boat", makeSingle(705, "minecraft:boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:oak_chest_boat", makeSingle(705, "minecraft:chest_boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:spruce_boat", makeSingle(705, "minecraft:boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:spruce_chest_boat", makeSingle(705, "minecraft:chest_boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:birch_boat", makeSingle(705, "minecraft:boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:birch_chest_boat", makeSingle(705, "minecraft:chest_boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:jungle_boat", makeSingle(705, "minecraft:boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:jungle_chest_boat", makeSingle(705, "minecraft:chest_boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:acacia_boat", makeSingle(705, "minecraft:boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:acacia_chest_boat", makeSingle(705, "minecraft:chest_boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:cherry_boat", makeSingle(705, "minecraft:boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:cherry_chest_boat", makeSingle(705, "minecraft:chest_boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:dark_oak_boat", makeSingle(705, "minecraft:boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:dark_oak_chest_boat", makeSingle(705, "minecraft:chest_boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:mangrove_boat", makeSingle(705, "minecraft:boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:mangrove_chest_boat", makeSingle(705, "minecraft:chest_boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:bamboo_raft", makeSingle(705, "minecraft:boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:bamboo_chest_raft", makeSingle(705, "minecraft:chest_boat"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:minecart", makeDouble(99, "MinecartRideable", 705, "minecraft:minecart"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:chest_minecart", makeDouble(99, "MinecartChest", 705, "minecraft:chest_minecart"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:furnace_minecart", makeDouble(99, "MinecartFurnace", 705, "minecraft:furnace_minecart"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:tnt_minecart", makeDouble(99, "MinecartTNT", 705, "minecraft:tnt_minecart"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:hopper_minecart", makeDouble(99, "MinecartHopper", 705, "minecraft:hopper_minecart"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:item_frame", makeDouble(99, "ItemFrame", 705, "minecraft:item_frame"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:glow_item_frame", makeSingle(705, "minecraft:glow_item_frame"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:pufferfish_bucket", makeSingle(705, "minecraft:pufferfish"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:salmon_bucket", makeSingle(705, "minecraft:salmon"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:cod_bucket", makeSingle(705, "minecraft:cod"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:tropical_fish_bucket", makeSingle(705, "minecraft:tropical_fish"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:axolotl_bucket", makeSingle(705, "minecraft:axolotl"));
        V704.ITEM_ID_TO_ENTITY_ID.put("minecraft:tadpole_bucket", makeSingle(705, "minecraft:tadpole"));
        (TILE_ID_UPDATE = new HashMap<String, String>()).put("Airportal", "minecraft:end_portal");
        V704.TILE_ID_UPDATE.put("Banner", "minecraft:banner");
        V704.TILE_ID_UPDATE.put("Beacon", "minecraft:beacon");
        V704.TILE_ID_UPDATE.put("Cauldron", "minecraft:brewing_stand");
        V704.TILE_ID_UPDATE.put("Chest", "minecraft:chest");
        V704.TILE_ID_UPDATE.put("Comparator", "minecraft:comparator");
        V704.TILE_ID_UPDATE.put("Control", "minecraft:command_block");
        V704.TILE_ID_UPDATE.put("DLDetector", "minecraft:daylight_detector");
        V704.TILE_ID_UPDATE.put("Dropper", "minecraft:dropper");
        V704.TILE_ID_UPDATE.put("EnchantTable", "minecraft:enchanting_table");
        V704.TILE_ID_UPDATE.put("EndGateway", "minecraft:end_gateway");
        V704.TILE_ID_UPDATE.put("EnderChest", "minecraft:ender_chest");
        V704.TILE_ID_UPDATE.put("FlowerPot", "minecraft:flower_pot");
        V704.TILE_ID_UPDATE.put("Furnace", "minecraft:furnace");
        V704.TILE_ID_UPDATE.put("Hopper", "minecraft:hopper");
        V704.TILE_ID_UPDATE.put("MobSpawner", "minecraft:mob_spawner");
        V704.TILE_ID_UPDATE.put("Music", "minecraft:noteblock");
        V704.TILE_ID_UPDATE.put("Piston", "minecraft:piston");
        V704.TILE_ID_UPDATE.put("RecordPlayer", "minecraft:jukebox");
        V704.TILE_ID_UPDATE.put("Sign", "minecraft:sign");
        V704.TILE_ID_UPDATE.put("Skull", "minecraft:skull");
        V704.TILE_ID_UPDATE.put("Structure", "minecraft:structure_block");
        V704.TILE_ID_UPDATE.put("Trap", "minecraft:dispenser");
        IGNORE_ABSENT_WALKERS = new HashSet<String>(Arrays.asList("Airportal", "DLDetector", "Comparator", "EnchantTable", "EndGateway", "Music", "Beacon", "Piston", "Structure", "EnderChest", "Skull", "Banner"));
    }
}
