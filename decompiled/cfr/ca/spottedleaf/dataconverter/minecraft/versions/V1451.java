/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;
import ca.spottedleaf.dataconverter.minecraft.converters.chunk.ConverterFlattenChunk;
import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterFlattenEntity;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.HelperBlockFlatteningV1450;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.HelperItemNameV102;
import ca.spottedleaf.dataconverter.minecraft.converters.itemstack.ConverterFlattenItemStack;
import ca.spottedleaf.dataconverter.minecraft.converters.itemstack.ConverterFlattenSpawnEgg;
import ca.spottedleaf.dataconverter.minecraft.converters.stats.ConverterFlattenStats;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.minecraft.walkers.tile_entity.DataWalkerTileEntities;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.Types;
import com.google.common.base.Splitter;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.fixes.BlockStateData;
import net.minecraft.util.datafix.fixes.EntityBlockStateFix;
import org.apache.commons.lang3.math.NumberUtils;

public final class V1451 {
    private static final int VERSION = 1451;
    private static transient /* synthetic */ String xCGEZsfMZo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static String packWithDot(String string) {
        Identifier resourceLocation = Identifier.tryParse(string);
        return resourceLocation != null ? resourceLocation.getNamespace() + "." + resourceLocation.getPath() : string;
    }

    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addWalker(1451, 0, "minecraft:trapped_chest", new DataWalkerItemLists("Items"));
        MCTypeRegistry.CHUNK.addStructureConverter(new ConverterFlattenChunk());
        MCTypeRegistry.CHUNK.addStructureWalker(1451, 1, (data, fromVersion, toVersion) -> {
            ListType sections;
            MapType level = data.getMap("Level");
            if (level == null) {
                return null;
            }
            WalkerUtils.convertList(MCTypeRegistry.ENTITY, level, "Entities", fromVersion, toVersion);
            WalkerUtils.convertList(MCTypeRegistry.TILE_ENTITY, level, "TileEntities", fromVersion, toVersion);
            ListType tileTicks = level.getList("TileTicks", ObjectType.MAP);
            if (tileTicks != null) {
                int len = tileTicks.size();
                for (int i = 0; i < len; ++i) {
                    MapType tileTick = tileTicks.getMap(i);
                    WalkerUtils.convert(MCTypeRegistry.BLOCK_NAME, tileTick, "i", fromVersion, toVersion);
                }
            }
            if ((sections = level.getList("Sections", ObjectType.MAP)) != null) {
                int len = sections.size();
                for (int i = 0; i < len; ++i) {
                    MapType section = sections.getMap(i);
                    WalkerUtils.convertList(MCTypeRegistry.BLOCK_STATE, section, "Palette", fromVersion, toVersion);
                }
            }
            return null;
        });
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:piston", new DataConverter<MapType, MapType>(1451, 2){
            private static transient /* synthetic */ String GyTdAKgUuO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                int blockId = data.getInt("blockId");
                int blockData = data.getInt("blockData") & 0xF;
                data.remove("blockId");
                data.remove("blockData");
                data.setMap("blockState", HelperBlockFlatteningV1450.getNBTForId(blockId << 4 | blockData).copy());
                return null;
            }
        });
        MCTypeRegistry.TILE_ENTITY.addWalker(1451, 2, "minecraft:piston", new DataWalkerTypePaths<MapType, MapType>(MCTypeRegistry.BLOCK_STATE, "blockState"));
        ConverterFlattenEntity.register();
        MCTypeRegistry.ITEM_STACK.addConverterForId("minecraft:filled_map", new DataConverter<MapType, MapType>(1451, 3){
            private static transient /* synthetic */ String rAdeJUZtuG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType tag = data.getMap("tag");
                if (tag == null) {
                    tag = Types.NBT.createEmptyMap();
                    data.setMap("tag", tag);
                }
                if (!tag.hasKey("map", ObjectType.NUMBER)) {
                    tag.setInt("map", data.getInt("Damage"));
                }
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:potion", new DataWalkerItems("Potion"));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:arrow", new DataWalkerTypePaths<MapType, MapType>(MCTypeRegistry.BLOCK_STATE, "inBlockState"));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:enderman", new DataWalkerTypePaths<MapType, MapType>(MCTypeRegistry.BLOCK_STATE, "carriedBlockState"));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:falling_block", new DataWalkerTypePaths<MapType, MapType>(MCTypeRegistry.BLOCK_STATE, "BlockState"));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:falling_block", new DataWalkerTileEntities("TileEntityData"));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:spectral_arrow", new DataWalkerTypePaths<MapType, MapType>(MCTypeRegistry.BLOCK_STATE, "inBlockState"));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:chest_minecart", new DataWalkerTypePaths<MapType, MapType>(MCTypeRegistry.BLOCK_STATE, "DisplayState"));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:chest_minecart", new DataWalkerItemLists("Items"));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:commandblock_minecart", new DataWalkerTypePaths<MapType, MapType>(MCTypeRegistry.BLOCK_STATE, "DisplayState"));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:commandblock_minecart", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.TEXT_COMPONENT, "LastOutput"));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:furnace_minecart", new DataWalkerTypePaths<MapType, MapType>(MCTypeRegistry.BLOCK_STATE, "DisplayState"));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:hopper_minecart", new DataWalkerTypePaths<MapType, MapType>(MCTypeRegistry.BLOCK_STATE, "DisplayState"));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:hopper_minecart", new DataWalkerItemLists("Items"));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:minecart", new DataWalkerTypePaths<MapType, MapType>(MCTypeRegistry.BLOCK_STATE, "DisplayState"));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:spawner_minecart", new DataWalkerTypePaths<MapType, MapType>(MCTypeRegistry.BLOCK_STATE, "DisplayState"));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:spawner_minecart", (data, fromVersion, toVersion) -> MCTypeRegistry.UNTAGGED_SPAWNER.convert((MapType)data, fromVersion, toVersion));
        MCTypeRegistry.ENTITY.addWalker(1451, 3, "minecraft:tnt_minecart", new DataWalkerTypePaths<MapType, MapType>(MCTypeRegistry.BLOCK_STATE, "DisplayState"));
        MCTypeRegistry.BLOCK_NAME.addConverter(new DataConverter<Object, Object>(1451, 4){
            private static transient /* synthetic */ String oQgEGmDqPk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public Object convert(Object data, long sourceVersion, long toVersion) {
                if (data instanceof Number) {
                    return HelperBlockFlatteningV1450.getNameForId(((Number)data).intValue());
                }
                if (data instanceof String) {
                    return HelperBlockFlatteningV1450.getNewBlockName((String)data);
                }
                return null;
            }
        });
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new ConverterFlattenItemStack());
        MCTypeRegistry.ITEM_STACK.addConverterForId("minecraft:spawn_egg", new ConverterFlattenSpawnEgg(1451, 5));
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:banner", new DataConverter<MapType, MapType>(1451, 5){
            private static transient /* synthetic */ String vpqHYtjkUH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                ListType patterns;
                Number base = data.getNumber("Base");
                if (base != null) {
                    data.setInt("Base", 15 - base.intValue());
                }
                if ((patterns = data.getList("Patterns", ObjectType.MAP)) != null) {
                    int len = patterns.size();
                    for (int i = 0; i < len; ++i) {
                        MapType pattern = patterns.getMap(i);
                        Number colour = pattern.getNumber("Color");
                        if (colour == null) continue;
                        pattern.setInt("Color", 15 - colour.intValue());
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.LEVEL.addStructureConverter(new DataConverter<MapType, MapType>(1451, 5){
            private final Splitter SPLITTER = Splitter.on(';').limit(5);
            private final Splitter LAYER_SPLITTER = Splitter.on(',');
            private final Splitter OLD_AMOUNT_SPLITTER = Splitter.on('x').limit(2);
            private final Splitter AMOUNT_SPLITTER = Splitter.on('*').limit(2);
            private final Splitter BLOCK_SPLITTER = Splitter.on(':').limit(3);
            private static transient /* synthetic */ String nXCGImwdVl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            private String fixGeneratorSettings(String generatorSettings) {
                String string4;
                int j;
                if (generatorSettings.isEmpty()) {
                    return "minecraft:bedrock,2*minecraft:dirt,minecraft:grass_block;1;village";
                }
                Iterator<String> iterator = this.SPLITTER.split(generatorSettings).iterator();
                String string2 = iterator.next();
                if (iterator.hasNext()) {
                    j = NumberUtils.toInt(string2, 0);
                    string4 = iterator.next();
                } else {
                    j = 0;
                    string4 = string2;
                }
                if (j >= 0 && j <= 3) {
                    StringBuilder stringBuilder = new StringBuilder();
                    Splitter splitter = j < 3 ? this.OLD_AMOUNT_SPLITTER : this.AMOUNT_SPLITTER;
                    stringBuilder.append(StreamSupport.stream(this.LAYER_SPLITTER.split(string4).spliterator(), false).map(stringx -> {
                        String string3;
                        int k;
                        List<String> list = splitter.splitToList((CharSequence)stringx);
                        if (list.size() == 2) {
                            k = NumberUtils.toInt(list.get(0));
                            string3 = list.get(1);
                        } else {
                            k = 1;
                            string3 = list.get(0);
                        }
                        List<String> list2 = this.BLOCK_SPLITTER.splitToList(string3);
                        int l = list2.get(0).equals("minecraft") ? 1 : 0;
                        String string5 = list2.get(l);
                        int m = j == 3 ? EntityBlockStateFix.getBlockId("minecraft:" + string5) : NumberUtils.toInt(string5, 0);
                        int n = l + 1;
                        int o = list2.size() > n ? NumberUtils.toInt(list2.get(n), 0) : 0;
                        return (String)(k == 1 ? "" : k + "*") + BlockStateData.getTag(m << 4 | o).get("Name").asString("");
                    }).collect(Collectors.joining(",")));
                    while (iterator.hasNext()) {
                        stringBuilder.append(';').append(iterator.next());
                    }
                    return stringBuilder.toString();
                }
                return "minecraft:bedrock,2*minecraft:dirt,minecraft:grass_block;1;village";
            }

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                if (!"flat".equalsIgnoreCase(data.getString("generatorName"))) {
                    return null;
                }
                String generatorOptions = data.getString("generatorOptions");
                if (generatorOptions == null) {
                    return null;
                }
                data.setString("generatorOptions", this.fixGeneratorSettings(generatorOptions));
                return null;
            }
        });
        MCTypeRegistry.STATS.addStructureConverter(ConverterFlattenStats.makeStatsConverter());
        MCTypeRegistry.OBJECTIVE.addStructureConverter(ConverterFlattenStats.makeObjectiveConverter());
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:jukebox", new DataConverter<MapType, MapType>(1451, 6){
            private static transient /* synthetic */ String VkXSvqSNTj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                int record = data.getInt("Record");
                if (record <= 0) {
                    return null;
                }
                data.remove("Record");
                String newItemId = ConverterFlattenItemStack.flattenItem(HelperItemNameV102.getNameFromId(record), 0);
                if (newItemId == null) {
                    return null;
                }
                MapType recordItem = Types.NBT.createEmptyMap();
                data.setMap("RecordItem", recordItem);
                recordItem.setString("id", newItemId);
                recordItem.setByte("Count", (byte)1);
                return null;
            }
        });
        MCTypeRegistry.STATS.addStructureWalker(1451, 6, (data, fromVersion, toVersion) -> {
            MapType stats = data.getMap("stats");
            if (stats == null) {
                return null;
            }
            WalkerUtils.convertKeys(MCTypeRegistry.BLOCK_NAME, stats, "minecraft:mined", fromVersion, toVersion);
            WalkerUtils.convertKeys(MCTypeRegistry.ITEM_NAME, stats, "minecraft:crafted", fromVersion, toVersion);
            WalkerUtils.convertKeys(MCTypeRegistry.ITEM_NAME, stats, "minecraft:used", fromVersion, toVersion);
            WalkerUtils.convertKeys(MCTypeRegistry.ITEM_NAME, stats, "minecraft:broken", fromVersion, toVersion);
            WalkerUtils.convertKeys(MCTypeRegistry.ITEM_NAME, stats, "minecraft:picked_up", fromVersion, toVersion);
            WalkerUtils.convertKeys(MCTypeRegistry.ITEM_NAME, stats, "minecraft:dropped", fromVersion, toVersion);
            WalkerUtils.convertKeys(MCTypeRegistry.ENTITY_NAME, stats, "minecraft:killed", fromVersion, toVersion);
            WalkerUtils.convertKeys(MCTypeRegistry.ENTITY_NAME, stats, "minecraft:killed_by", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.OBJECTIVE.addStructureHook(1451, 6, new DataHook<MapType, MapType>(){
            private static transient /* synthetic */ String ZgqUMgzqst = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType preHook(MapType data, long fromVersion, long toVersion) {
                String id;
                String type;
                String criteriaName = data.getString("CriteriaName");
                if (criteriaName != null) {
                    int index = criteriaName.indexOf(58);
                    if (index < 0) {
                        type = "_special";
                        id = criteriaName;
                    } else {
                        try {
                            type = Identifier.bySeparator(criteriaName.substring(0, index), '.').toString();
                            id = Identifier.bySeparator(criteriaName.substring(index + 1), '.').toString();
                        }
                        catch (Exception ex) {
                            type = "_special";
                            id = criteriaName;
                        }
                    }
                } else {
                    type = null;
                    id = null;
                }
                if (type != null && id != null) {
                    MapType criteriaType = Types.NBT.createEmptyMap();
                    data.setMap("CriteriaType", criteriaType);
                    criteriaType.setString("type", type);
                    criteriaType.setString("id", id);
                }
                return null;
            }

            @Override
            public MapType postHook(MapType data, long fromVersion, long toVersion) {
                Object newName;
                MapType criteriaType = data.getMap("CriteriaType");
                if (criteriaType == null) {
                    newName = null;
                } else {
                    String type = criteriaType.getString("type");
                    String id = criteriaType.getString("id");
                    newName = type != null && id != null ? ("_special".equals(type) ? id : V1451.packWithDot(type) + ":" + V1451.packWithDot(id)) : null;
                }
                if (newName != null) {
                    data.remove("CriteriaType");
                    data.setString("CriteriaName", (String)newName);
                }
                return null;
            }
        });
        MCTypeRegistry.OBJECTIVE.addStructureWalker(1451, 6, (data, fromVersion, toVersion) -> {
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, data, "DisplayName", fromVersion, toVersion);
            MapType criteriaType = data.getMap("CriteriaType");
            if (criteriaType == null) {
                return null;
            }
            String type = criteriaType.getString("type");
            if (type == null) {
                return null;
            }
            switch (type) {
                case "minecraft:mined": {
                    WalkerUtils.convert(MCTypeRegistry.BLOCK_NAME, criteriaType, "id", fromVersion, toVersion);
                    break;
                }
                case "minecraft:crafted": 
                case "minecraft:used": 
                case "minecraft:broken": 
                case "minecraft:picked_up": 
                case "minecraft:dropped": {
                    WalkerUtils.convert(MCTypeRegistry.ITEM_NAME, criteriaType, "id", fromVersion, toVersion);
                    break;
                }
                case "minecraft:killed": 
                case "minecraft:killed_by": {
                    WalkerUtils.convert(MCTypeRegistry.ENTITY_NAME, criteriaType, "id", fromVersion, toVersion);
                }
            }
            return null;
        });
        MCTypeRegistry.STRUCTURE_FEATURE.addStructureConverter(new DataConverter<MapType, MapType>(1451, 7){
            private static transient /* synthetic */ String KGmKXfegVM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            private static void convertToBlockState(MapType data, String path) {
                Number number = data.getNumber(path);
                if (number == null) {
                    return;
                }
                data.setMap(path, HelperBlockFlatteningV1450.getNBTForId(number.intValue() << 4).copy());
            }

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                ListType children = data.getList("Children", ObjectType.MAP);
                if (children == null) {
                    return null;
                }
                int len = children.size();
                block8: for (int i = 0; i < len; ++i) {
                    String id;
                    MapType child = children.getMap(i);
                    switch (id = child.getString("id")) {
                        case "ViF": {
                            8.convertToBlockState(child, "CA");
                            8.convertToBlockState(child, "CB");
                            continue block8;
                        }
                        case "ViDF": {
                            8.convertToBlockState(child, "CA");
                            8.convertToBlockState(child, "CB");
                            8.convertToBlockState(child, "CC");
                            8.convertToBlockState(child, "CD");
                        }
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:villager", new DataConverter<MapType, MapType>(1451, 7){
            private static transient /* synthetic */ String uHbrGpXbVl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            private static void convertPumpkin(MapType data, String path) {
                MapType item = data.getMap(path);
                if (item == null) {
                    return;
                }
                String id = item.getString("id");
                if (id.equals("minecraft:carved_pumpkin")) {
                    item.setString("id", "minecraft:pumpkin");
                }
            }

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                ListType recipes;
                MapType offers = data.getMap("Offers");
                if (offers != null && (recipes = offers.getList("Recipes", ObjectType.MAP)) != null) {
                    int len = recipes.size();
                    for (int i = 0; i < len; ++i) {
                        MapType recipe = recipes.getMap(i);
                        9.convertPumpkin(recipe, "buy");
                        9.convertPumpkin(recipe, "buyB");
                        9.convertPumpkin(recipe, "sell");
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.STRUCTURE_FEATURE.addStructureWalker(1451, 7, (data, fromVersion, toVersion) -> {
            ListType list = data.getListUnchecked("Children");
            if (list == null) {
                return null;
            }
            int len = list.size();
            for (int i = 0; i < len; ++i) {
                MapType child = list.getMap(i, null);
                if (child == null) continue;
                WalkerUtils.convert(MCTypeRegistry.BLOCK_STATE, child, "CA", fromVersion, toVersion);
                WalkerUtils.convert(MCTypeRegistry.BLOCK_STATE, child, "CB", fromVersion, toVersion);
                WalkerUtils.convert(MCTypeRegistry.BLOCK_STATE, child, "CC", fromVersion, toVersion);
                WalkerUtils.convert(MCTypeRegistry.BLOCK_STATE, child, "CD", fromVersion, toVersion);
            }
            return null;
        });
    }

    private V1451() {
    }
}

