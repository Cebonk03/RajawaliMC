// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import com.mojang.logging.LogUtils;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.HelperItemNameV102;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.minecraft.hooks.DataHookEnforceNamespacedID;
import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;
import ca.spottedleaf.dataconverter.minecraft.hooks.DataHookValueTypeEnforceNamespaced;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.minecraft.walkers.item_name.DataWalkerItemNames;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.minecraft.walkers.tile_entity.DataWalkerTileEntities;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.block_name.DataWalkerBlockNames;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.Map;
import org.slf4j.Logger;

public final class V99
{
    private static final Logger LOGGER;
    public static final int VERSION = 99;
    private static final Map<String, String> ITEM_ID_TO_TILE_ENTITY_ID;
    
    private static void registerProjectile(final String id) {
        MCTypeRegistry.ENTITY.addWalker(99, id, new DataWalkerBlockNames(new String[] { "inTile" }));
    }
    
    private static void registerInventory(final String id) {
        MCTypeRegistry.TILE_ENTITY.addWalker(99, id, new DataWalkerItemLists(new String[] { "Items" }));
    }
    
    static void registerSign(final int version, final String id) {
        MCTypeRegistry.TILE_ENTITY.addWalker(version, id, (data, fromVersion, toVersion) -> {
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, data, "Text1", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, data, "Text2", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, data, "Text3", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, data, "Text4", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, data, "FilteredText1", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, data, "FilteredText2", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, data, "FilteredText3", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, data, "FilteredText4", fromVersion, toVersion);
            return null;
        });
    }
    
    public static void register() {
        MCTypeRegistry.ENTITY.addStructureWalker(99, (data, fromVersion, toVersion) -> {
            WalkerUtils.convert(MCTypeRegistry.ENTITY, data, "Riding", fromVersion, toVersion);
            return MCTypeRegistry.ENTITY_EQUIPMENT.convert(data, fromVersion, toVersion);
        });
        MCTypeRegistry.ENTITY_EQUIPMENT.addStructureWalker(99, new DataWalkerItemLists(new String[] { "Equipment" }));
        MCTypeRegistry.ENTITY.addWalker(99, "Item", new DataWalkerItems(new String[] { "Item" }));
        registerProjectile("ThrownEgg");
        MCTypeRegistry.ENTITY.addWalker(99, "Arrow", new DataWalkerBlockNames(new String[] { "inTile" }));
        MCTypeRegistry.ENTITY.addWalker(99, "TippedArrow", new DataWalkerBlockNames(new String[] { "inTile" }));
        MCTypeRegistry.ENTITY.addWalker(99, "SpectralArrow", new DataWalkerBlockNames(new String[] { "inTile" }));
        registerProjectile("Snowball");
        registerProjectile("Fireball");
        registerProjectile("SmallFireball");
        registerProjectile("ThrownEnderpearl");
        MCTypeRegistry.ENTITY.addWalker(99, "ThrownPotion", new DataWalkerBlockNames(new String[] { "inTile" }));
        MCTypeRegistry.ENTITY.addWalker(99, "ThrownPotion", new DataWalkerItems(new String[] { "Potion" }));
        registerProjectile("ThrownExpBottle");
        MCTypeRegistry.ENTITY.addWalker(99, "ItemFrame", new DataWalkerItems(new String[] { "Item" }));
        registerProjectile("WitherSkull");
        MCTypeRegistry.ENTITY.addWalker(99, "FallingSand", new DataWalkerBlockNames(new String[] { "Block" }));
        MCTypeRegistry.ENTITY.addWalker(99, "FallingSand", new DataWalkerTileEntities(new String[] { "TileEntityData" }));
        MCTypeRegistry.ENTITY.addWalker(99, "FireworksRocketEntity", new DataWalkerItems(new String[] { "FireworksItem" }));
        MCTypeRegistry.ENTITY.addWalker(99, "Minecart", new DataWalkerBlockNames(new String[] { "DisplayTile" }));
        MCTypeRegistry.ENTITY.addWalker(99, "Minecart", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(99, "Minecart", (data, fromVersion, toVersion) -> MCTypeRegistry.UNTAGGED_SPAWNER.convert(data, fromVersion, toVersion));
        MCTypeRegistry.ENTITY.addWalker(99, "MinecartRideable", new DataWalkerBlockNames(new String[] { "DisplayTile" }));
        MCTypeRegistry.ENTITY.addWalker(99, "MinecartChest", new DataWalkerBlockNames(new String[] { "DisplayTile" }));
        MCTypeRegistry.ENTITY.addWalker(99, "MinecartChest", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(99, "MinecartFurnace", new DataWalkerBlockNames(new String[] { "DisplayTile" }));
        MCTypeRegistry.ENTITY.addWalker(99, "MinecartTNT", new DataWalkerBlockNames(new String[] { "DisplayTile" }));
        MCTypeRegistry.ENTITY.addWalker(99, "MinecartSpawner", new DataWalkerBlockNames(new String[] { "DisplayTile" }));
        MCTypeRegistry.ENTITY.addWalker(99, "MinecartSpawner", (data, fromVersion, toVersion) -> MCTypeRegistry.UNTAGGED_SPAWNER.convert(data, fromVersion, toVersion));
        MCTypeRegistry.ENTITY.addWalker(99, "MinecartHopper", new DataWalkerBlockNames(new String[] { "DisplayTile" }));
        MCTypeRegistry.ENTITY.addWalker(99, "MinecartHopper", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(99, "MinecartCommandBlock", new DataWalkerBlockNames(new String[] { "DisplayTile" }));
        MCTypeRegistry.ENTITY.addWalker(99, "MinecartCommandBlock", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.TEXT_COMPONENT, new String[] { "LastOutput" }));
        MCTypeRegistry.ENTITY.addWalker(99, "Enderman", new DataWalkerBlockNames(new String[] { "carried" }));
        MCTypeRegistry.ENTITY.addWalker(99, "EntityHorse", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(99, "EntityHorse", new DataWalkerItems(new String[] { "ArmorItem", "SaddleItem" }));
        MCTypeRegistry.ENTITY.addWalker(99, "Villager", new DataWalkerItemLists(new String[] { "Inventory" }));
        MCTypeRegistry.ENTITY.addWalker(99, "Villager", (data, fromVersion, toVersion) -> {
            WalkerUtils.convertList(MCTypeRegistry.VILLAGER_TRADE, data.getMap("Offers"), "Recipes", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.ENTITY.addWalker(99, "AreaEffectCloud", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.PARTICLE, new String[] { "Particle" }));
        MCTypeRegistry.TILE_ENTITY.addStructureWalker(99, (data, fromVersion, toVersion) -> {
            WalkerUtils.convert(MCTypeRegistry.DATA_COMPONENTS, data, "components", fromVersion, toVersion);
            return null;
        });
        registerInventory("Furnace");
        registerInventory("Chest");
        MCTypeRegistry.TILE_ENTITY.addWalker(99, "RecordPlayer", new DataWalkerItems(new String[] { "RecordItem" }));
        registerInventory("Trap");
        registerInventory("Dropper");
        registerSign(99, "Sign");
        MCTypeRegistry.TILE_ENTITY.addWalker(99, "MobSpawner", (data, fromVersion, toVersion) -> MCTypeRegistry.UNTAGGED_SPAWNER.convert(data, fromVersion, toVersion));
        registerInventory("Cauldron");
        MCTypeRegistry.TILE_ENTITY.addWalker(99, "Control", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.DATACONVERTER_CUSTOM_TYPE_COMMAND, new String[] { "Command" }));
        MCTypeRegistry.TILE_ENTITY.addWalker(99, "Control", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.TEXT_COMPONENT, new String[] { "LastOutput" }));
        registerInventory("Hopper");
        MCTypeRegistry.TILE_ENTITY.addWalker(99, "FlowerPot", new DataWalkerItemNames(new String[] { "Item" }));
        MCTypeRegistry.LEVEL.addStructureWalker(99, (data, fromVersion, toVersion) -> {
            WalkerUtils.convertListPath(MCTypeRegistry.TEXT_COMPONENT, data, "CustomBossEvents", "Name", fromVersion, toVersion);
            return MCTypeRegistry.LIGHTWEIGHT_LEVEL.convert(data, fromVersion, toVersion);
        });
        MCTypeRegistry.ITEM_STACK.addStructureWalker(99, (data, fromVersion, toVersion) -> {
            WalkerUtils.convert(MCTypeRegistry.ITEM_NAME, data, "id", fromVersion, toVersion);
            final MapType tag = data.getMap("tag");
            if (tag == null) {
                return null;
            }
            else {
                final String itemId = getStringId(data.getGeneric("id"));
                WalkerUtils.convertList(MCTypeRegistry.ITEM_STACK, tag, "Items", fromVersion, toVersion);
                WalkerUtils.convertList(MCTypeRegistry.ITEM_STACK, tag, "ChargedProjectiles", fromVersion, toVersion);
                if ("minecraft:written_book".equals(itemId)) {
                    WalkerUtils.convertList(MCTypeRegistry.TEXT_COMPONENT, tag, "pages", fromVersion, toVersion);
                    WalkerUtils.convertList(MCTypeRegistry.TEXT_COMPONENT, tag, "filtered_pages", fromVersion, toVersion);
                }
                MapType entityTag = tag.getMap("EntityTag");
                if (entityTag != null) {
                    String entityId;
                    if ("minecraft:armor_stand".equals(itemId)) {
                        entityId = "ArmorStand";
                    }
                    else if ("minecraft:item_frame".equals(itemId)) {
                        entityId = "ItemFrame";
                    }
                    else if ("minecraft:painting".equals(itemId)) {
                        entityId = "Painting";
                    }
                    else {
                        entityId = entityTag.getString("id");
                    }
                    boolean removeId;
                    if (entityId == null) {
                        if (!"minecraft:air".equals(itemId)) {
                            V99.LOGGER.warn("Unable to resolve Entity for ItemStack (V99): " + String.valueOf(data.getGeneric("id")));
                        }
                        removeId = false;
                    }
                    else {
                        removeId = !entityTag.hasKey("id", ObjectType.STRING);
                        if (removeId) {
                            entityTag.setString("id", entityId);
                        }
                    }
                    final MapType replace = MCTypeRegistry.ENTITY.convert(entityTag, fromVersion, toVersion);
                    if (replace != null) {
                        entityTag = replace;
                        tag.setMap("EntityTag", entityTag);
                    }
                    if (removeId) {
                        entityTag.remove("id");
                    }
                }
                MapType blockEntityTag = tag.getMap("BlockEntityTag");
                if (blockEntityTag != null) {
                    final String entityId2 = V99.ITEM_ID_TO_TILE_ENTITY_ID.get(itemId);
                    boolean removeId2;
                    if (entityId2 == null) {
                        if (!"minecraft:air".equals(itemId)) {
                            V99.LOGGER.warn("Unable to resolve BlockEntity for ItemStack (V99): " + String.valueOf(data.getGeneric("id")));
                        }
                        removeId2 = false;
                    }
                    else {
                        removeId2 = !blockEntityTag.hasKey("id", ObjectType.STRING);
                        blockEntityTag.setString("id", entityId2);
                    }
                    final MapType replace2 = MCTypeRegistry.TILE_ENTITY.convert(blockEntityTag, fromVersion, toVersion);
                    if (replace2 != null) {
                        blockEntityTag = replace2;
                        tag.setMap("BlockEntityTag", blockEntityTag);
                    }
                    if (removeId2) {
                        blockEntityTag.remove("id");
                    }
                }
                WalkerUtils.convertList(MCTypeRegistry.BLOCK_NAME, tag, "CanDestroy", fromVersion, toVersion);
                WalkerUtils.convertList(MCTypeRegistry.BLOCK_NAME, tag, "CanPlaceOn", fromVersion, toVersion);
                return null;
            }
        });
        MCTypeRegistry.PLAYER.addStructureWalker(99, new DataWalkerItemLists(new String[] { "Inventory", "EnderItems" }));
        MCTypeRegistry.CHUNK.addStructureWalker(99, (data, fromVersion, toVersion) -> {
            final MapType level = data.getMap("Level");
            if (level == null) {
                return null;
            }
            else {
                WalkerUtils.convertList(MCTypeRegistry.ENTITY, level, "Entities", fromVersion, toVersion);
                WalkerUtils.convertList(MCTypeRegistry.TILE_ENTITY, level, "TileEntities", fromVersion, toVersion);
                final ListType tileTicks = level.getList("TileTicks", ObjectType.MAP);
                if (tileTicks != null) {
                    for (int i = 0, len = tileTicks.size(); i < len; ++i) {
                        final MapType tileTick = tileTicks.getMap(i);
                        WalkerUtils.convert(MCTypeRegistry.BLOCK_NAME, tileTick, "i", fromVersion, toVersion);
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.ENTITY_CHUNK.addStructureWalker(99, (data, fromVersion, toVersion) -> {
            WalkerUtils.convertList(MCTypeRegistry.ENTITY, data, "Entities", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.SAVED_DATA_MAP_DATA.addStructureWalker(99, (root, fromVersion, toVersion) -> {
            WalkerUtils.convertListPath(MCTypeRegistry.TEXT_COMPONENT, root, "banners", "Name", fromVersion, toVersion);
            WalkerUtils.convertListPath(MCTypeRegistry.TEXT_COMPONENT, root.getMap("data"), "banners", "Name", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.SAVED_DATA_SCOREBOARD.addStructureWalker(99, (root, fromVersion, toVersion) -> {
            final MapType data2 = root.getMap("data");
            if (data2 == null) {
                return null;
            }
            else {
                WalkerUtils.convertList(MCTypeRegistry.OBJECTIVE, data2, "Objectives", fromVersion, toVersion);
                WalkerUtils.convertList(MCTypeRegistry.TEAM, data2, "Teams", fromVersion, toVersion);
                WalkerUtils.convertListPath(MCTypeRegistry.TEXT_COMPONENT, data2, "PlayerScores", "display", fromVersion, toVersion);
                return null;
            }
        });
        MCTypeRegistry.SAVED_DATA_STRUCTURE_FEATURE_INDICES.addStructureWalker(99, (root, fromVersion, toVersion) -> {
            final MapType data3 = root.getMap("data");
            if (data3 == null) {
                return null;
            }
            else {
                WalkerUtils.convertValues(MCTypeRegistry.STRUCTURE_FEATURE, data3, "Features", fromVersion, toVersion);
                return null;
            }
        });
        MCTypeRegistry.TEAM.addStructureWalker(99, (root, fromVersion, toVersion) -> {
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, root, "MemberNamePrefix", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, root, "MemberNameSuffix", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, root, "DisplayName", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.VILLAGER_TRADE.addStructureWalker(99, (root, fromVersion, toVersion) -> {
            WalkerUtils.convert(MCTypeRegistry.ITEM_STACK, root, "buy", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.ITEM_STACK, root, "buyB", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.ITEM_STACK, root, "sell", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.STRUCTURE.addStructureWalker(99, (root, fromVersion, toVersion) -> {
            WalkerUtils.convertListPath(MCTypeRegistry.ENTITY, root, "entities", "nbt", fromVersion, toVersion);
            WalkerUtils.convertListPath(MCTypeRegistry.TILE_ENTITY, root, "blocks", "nbt", fromVersion, toVersion);
            WalkerUtils.convertList(MCTypeRegistry.BLOCK_STATE, root, "palette", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.BLOCK_NAME.addStructureHook(99, new DataHookValueTypeEnforceNamespaced());
        MCTypeRegistry.ITEM_NAME.addStructureHook(99, new DataHookValueTypeEnforceNamespaced());
        MCTypeRegistry.ITEM_STACK.addStructureHook(99, new DataHookEnforceNamespacedID());
    }
    
    private static String getStringId(final Object id) {
        if (id instanceof final String string) {
            return string;
        }
        if (id instanceof final Number number) {
            return HelperItemNameV102.getNameFromId(number.intValue());
        }
        return null;
    }
    
    private V99() {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        (ITEM_ID_TO_TILE_ENTITY_ID = new HashMap<String, String>()).put("minecraft:furnace", "Furnace");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:lit_furnace", "Furnace");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:chest", "Chest");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:trapped_chest", "Chest");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:ender_chest", "EnderChest");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:jukebox", "RecordPlayer");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:dispenser", "Trap");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:dropper", "Dropper");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:sign", "Sign");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:mob_spawner", "MobSpawner");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:noteblock", "Music");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:brewing_stand", "Cauldron");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:enhanting_table", "EnchantTable");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:command_block", "CommandBlock");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:beacon", "Beacon");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:skull", "Skull");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:daylight_detector", "DLDetector");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:hopper", "Hopper");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:banner", "Banner");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:flower_pot", "FlowerPot");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:repeating_command_block", "CommandBlock");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:chain_command_block", "CommandBlock");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:standing_sign", "Sign");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:wall_sign", "Sign");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:piston_head", "Piston");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:daylight_detector_inverted", "DLDetector");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:unpowered_comparator", "Comparator");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:powered_comparator", "Comparator");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:wall_banner", "Banner");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:standing_banner", "Banner");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:structure_block", "Structure");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:end_portal", "Airportal");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:end_gateway", "EndGateway");
        V99.ITEM_ID_TO_TILE_ENTITY_ID.put("minecraft:shield", "Banner");
    }
}
