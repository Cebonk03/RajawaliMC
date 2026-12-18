/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.minecraft.converters.itemstack.ConverterItemStackToDataComponents;
import ca.spottedleaf.dataconverter.minecraft.converters.particle.ConverterParticleToNBT;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.Types;
import java.util.HashMap;
import java.util.Map;

public final class V3818 {
    private static final int VERSION = 3818;
    private static final String[] BANNER_COLOURS = new String[]{"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
    private static transient /* synthetic */ String fZloUQMelf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static String getBannerColour(int id) {
        return id >= 0 && id < BANNER_COLOURS.length ? BANNER_COLOURS[id] : BANNER_COLOURS[0];
    }

    public static void register() {
        MCTypeRegistry.HOTBAR.addStructureConverter(new DataConverter<MapType, MapType>(3818){
            private static transient /* synthetic */ String iJowBRnzPy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                for (String key : data.keys()) {
                    ListType itemList = data.getList(key, ObjectType.MAP);
                    if (itemList == null) continue;
                    int len = itemList.size();
                    for (int i = 0; i < len; ++i) {
                        MapType item = itemList.getMap(i);
                        String id = item.getString("id");
                        int count = item.getInt("Count");
                        if (!"minecraft:air".equals(id) && count > 0) continue;
                        itemList.setMap(i, item.getTypeUtil().createEmptyMap());
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:beehive", new DataConverter<MapType, MapType>(3818){
            private static transient /* synthetic */ String RejlmnVduR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                RenameHelper.renameSingle(data, "Bees", "bees");
                ListType bees = data.getList("bees", ObjectType.MAP);
                if (bees != null) {
                    int len = bees.size();
                    for (int i = 0; i < len; ++i) {
                        MapType bee = bees.getMap(i);
                        RenameHelper.renameSingle(bee, "EntityData", "entity_data");
                        RenameHelper.renameSingle(bee, "TicksInHive", "ticks_in_hive");
                        RenameHelper.renameSingle(bee, "MinOccupationTicks", "min_ticks_in_hive");
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.TILE_ENTITY.addWalker(3818, "minecraft:beehive", (root, fromVersion, toVersion) -> {
            WalkerUtils.convertListPath(MCTypeRegistry.ENTITY, root, "bees", "entity_data", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:banner", new DataConverter<MapType, MapType>(3818, 1){
            private static final Map<String, String> PATTERN_UPDATE = new HashMap<String, String>();
            private static transient /* synthetic */ String HmsSuFwLfR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                ListType patterns = data.getList("Patterns", ObjectType.MAP);
                if (patterns != null) {
                    int len = patterns.size();
                    for (int i = 0; i < len; ++i) {
                        String renamed;
                        MapType pattern = patterns.getMap(i);
                        String patternName = pattern.getString("Pattern");
                        if (patternName != null && (renamed = PATTERN_UPDATE.get(patternName)) != null) {
                            pattern.setString("Pattern", renamed);
                        }
                        RenameHelper.renameSingle(pattern, "Pattern", "pattern");
                        String newColour = V3818.getBannerColour(pattern.getInt("Color"));
                        pattern.setString("Color", newColour);
                        RenameHelper.renameSingle(pattern, "Color", "color");
                    }
                }
                RenameHelper.renameSingle(data, "Patterns", "patterns");
                return null;
            }

            static {
                PATTERN_UPDATE.put("b", "minecraft:base");
                PATTERN_UPDATE.put("bl", "minecraft:square_bottom_left");
                PATTERN_UPDATE.put("br", "minecraft:square_bottom_right");
                PATTERN_UPDATE.put("tl", "minecraft:square_top_left");
                PATTERN_UPDATE.put("tr", "minecraft:square_top_right");
                PATTERN_UPDATE.put("bs", "minecraft:stripe_bottom");
                PATTERN_UPDATE.put("ts", "minecraft:stripe_top");
                PATTERN_UPDATE.put("ls", "minecraft:stripe_left");
                PATTERN_UPDATE.put("rs", "minecraft:stripe_right");
                PATTERN_UPDATE.put("cs", "minecraft:stripe_center");
                PATTERN_UPDATE.put("ms", "minecraft:stripe_middle");
                PATTERN_UPDATE.put("drs", "minecraft:stripe_downright");
                PATTERN_UPDATE.put("dls", "minecraft:stripe_downleft");
                PATTERN_UPDATE.put("ss", "minecraft:small_stripes");
                PATTERN_UPDATE.put("cr", "minecraft:cross");
                PATTERN_UPDATE.put("sc", "minecraft:straight_cross");
                PATTERN_UPDATE.put("bt", "minecraft:triangle_bottom");
                PATTERN_UPDATE.put("tt", "minecraft:triangle_top");
                PATTERN_UPDATE.put("bts", "minecraft:triangles_bottom");
                PATTERN_UPDATE.put("tts", "minecraft:triangles_top");
                PATTERN_UPDATE.put("ld", "minecraft:diagonal_left");
                PATTERN_UPDATE.put("rd", "minecraft:diagonal_up_right");
                PATTERN_UPDATE.put("lud", "minecraft:diagonal_up_left");
                PATTERN_UPDATE.put("rud", "minecraft:diagonal_right");
                PATTERN_UPDATE.put("mc", "minecraft:circle");
                PATTERN_UPDATE.put("mr", "minecraft:rhombus");
                PATTERN_UPDATE.put("vh", "minecraft:half_vertical");
                PATTERN_UPDATE.put("hh", "minecraft:half_horizontal");
                PATTERN_UPDATE.put("vhr", "minecraft:half_vertical_right");
                PATTERN_UPDATE.put("hhb", "minecraft:half_horizontal_bottom");
                PATTERN_UPDATE.put("bo", "minecraft:border");
                PATTERN_UPDATE.put("cbo", "minecraft:curly_border");
                PATTERN_UPDATE.put("gra", "minecraft:gradient");
                PATTERN_UPDATE.put("gru", "minecraft:gradient_up");
                PATTERN_UPDATE.put("bri", "minecraft:bricks");
                PATTERN_UPDATE.put("glb", "minecraft:globe");
                PATTERN_UPDATE.put("cre", "minecraft:creeper");
                PATTERN_UPDATE.put("sku", "minecraft:skull");
                PATTERN_UPDATE.put("flo", "minecraft:flower");
                PATTERN_UPDATE.put("moj", "minecraft:mojang");
                PATTERN_UPDATE.put("pig", "minecraft:piglin");
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:arrow", new DataConverter<MapType, MapType>(3818, 2){
            private static transient /* synthetic */ String niAqTTvbAY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                Object potion = data.getGeneric("Potion");
                Object customPotionEffects = data.getGeneric("custom_potion_effects");
                Object color = data.getGeneric("Color");
                if (potion == null && customPotionEffects == null && color == null) {
                    return null;
                }
                data.remove("Potion");
                data.remove("custom_potion_effects");
                data.remove("Color");
                MapType item = data.getMap("item");
                if (item == null) {
                    return null;
                }
                MapType tag = item.getOrCreateMap("tag");
                if (potion != null) {
                    tag.setGeneric("Potion", potion);
                }
                if (customPotionEffects != null) {
                    tag.setGeneric("custom_potion_effects", customPotionEffects);
                }
                if (color != null) {
                    tag.setGeneric("CustomPotionColor", color);
                }
                return null;
            }
        });
        MCTypeRegistry.DATA_COMPONENTS.addStructureWalker(3818, 3, new DataWalker<MapType>(){
            private static transient /* synthetic */ String iQtJRNTQgF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            private static void walkBlockPredicates(MapType root, long fromVersion, long toVersion) {
                if (root.hasKey("blocks", ObjectType.STRING)) {
                    WalkerUtils.convert(MCTypeRegistry.BLOCK_NAME, root, "blocks", fromVersion, toVersion);
                } else if (root.hasKey("blocks", ObjectType.LIST)) {
                    WalkerUtils.convertList(MCTypeRegistry.BLOCK_NAME, root, "blocks", fromVersion, toVersion);
                }
            }

            @Override
            public MapType walk(MapType root, long fromVersion, long toVersion) {
                ListType pages;
                MapType canPlaceOn;
                WalkerUtils.convertListPath(MCTypeRegistry.ENTITY, root, "minecraft:bees", "entity_data", fromVersion, toVersion);
                WalkerUtils.convert(MCTypeRegistry.TILE_ENTITY, root, "minecraft:block_entity_data", fromVersion, toVersion);
                WalkerUtils.convertList(MCTypeRegistry.ITEM_STACK, root, "minecraft:bundle_contents", fromVersion, toVersion);
                MapType canBreak = root.getMap("minecraft:can_break");
                if (canBreak != null) {
                    ListType predicates = canBreak.getList("predicates", ObjectType.MAP);
                    if (predicates != null) {
                        int len = predicates.size();
                        for (int i = 0; i < len; ++i) {
                            5.walkBlockPredicates(predicates.getMap(i), fromVersion, toVersion);
                        }
                    }
                    5.walkBlockPredicates(canBreak, fromVersion, toVersion);
                }
                if ((canPlaceOn = root.getMap("minecraft:can_place_on")) != null) {
                    ListType predicates = canPlaceOn.getList("predicates", ObjectType.MAP);
                    if (predicates != null) {
                        int len = predicates.size();
                        for (int i = 0; i < len; ++i) {
                            5.walkBlockPredicates(predicates.getMap(i), fromVersion, toVersion);
                        }
                    }
                    5.walkBlockPredicates(canPlaceOn, fromVersion, toVersion);
                }
                WalkerUtils.convertList(MCTypeRegistry.ITEM_STACK, root, "minecraft:charged_projectiles", fromVersion, toVersion);
                WalkerUtils.convertListPath(MCTypeRegistry.ITEM_STACK, root, "minecraft:container", "item", fromVersion, toVersion);
                WalkerUtils.convert(MCTypeRegistry.ENTITY, root, "minecraft:entity_data", fromVersion, toVersion);
                WalkerUtils.convertList(MCTypeRegistry.ITEM_NAME, root, "minecraft:pot_decorations", fromVersion, toVersion);
                WalkerUtils.convert(MCTypeRegistry.ITEM_STACK, root.getMap("minecraft:food"), "using_converts_to", fromVersion, toVersion);
                WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, root, "minecraft:custom_name", fromVersion, toVersion);
                WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, root, "minecraft:item_name", fromVersion, toVersion);
                WalkerUtils.convertList(MCTypeRegistry.TEXT_COMPONENT, root, "minecraft:lore", fromVersion, toVersion);
                MapType writtenBookContent = root.getMap("minecraft:written_book_content");
                if (writtenBookContent != null && (pages = writtenBookContent.getListUnchecked("pages")) != null) {
                    int len = pages.size();
                    for (int i = 0; i < len; ++i) {
                        Object pageGeneric = pages.getGeneric(i);
                        if (pageGeneric instanceof String) {
                            String string = (String)pageGeneric;
                            Object convertedGeneric = MCTypeRegistry.TEXT_COMPONENT.convert(string, fromVersion, toVersion);
                            if (convertedGeneric == null) continue;
                            pages.setGeneric(i, convertedGeneric);
                            continue;
                        }
                        if (!(pageGeneric instanceof MapType)) continue;
                        MapType mapType = (MapType)pageGeneric;
                        WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, mapType, "raw", fromVersion, toVersion);
                        WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, mapType, "filtered", fromVersion, toVersion);
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.PARTICLE.addStructureConverter(new DataConverter<Object, Object>(3818, 4){
            private static transient /* synthetic */ String mtoXomxjfA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(Object input, long sourceVersion, long toVersion) {
                if (!(input instanceof String)) {
                    return null;
                }
                String flat = (String)input;
                return ConverterParticleToNBT.convert(flat, Types.NBT);
            }
        });
        MCTypeRegistry.PARTICLE.addStructureWalker(3818, 4, (input, fromVersion, toVersion) -> {
            if (!(input instanceof MapType)) {
                return null;
            }
            MapType root = (MapType)input;
            WalkerUtils.convert(MCTypeRegistry.ITEM_STACK, root, "item", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.BLOCK_STATE, root, "block_state", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(3818, 5){
            private static transient /* synthetic */ String qXsgDKKlQk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                return ConverterItemStackToDataComponents.convertItem(data);
            }
        });
        MCTypeRegistry.ITEM_STACK.addStructureWalker(3818, 5, (root, fromVersion, toVersion) -> {
            WalkerUtils.convert(MCTypeRegistry.ITEM_NAME, root, "id", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.DATA_COMPONENTS, root, "components", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:area_effect_cloud", new DataConverter<MapType, MapType>(3818, 6){
            private static transient /* synthetic */ String WuECGvXKmt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                Object color = data.getGeneric("Color");
                Object effects = data.getGeneric("effects");
                Object potion = data.getGeneric("Potion");
                if (color == null && effects == null && potion == null) {
                    return null;
                }
                data.remove("Color");
                data.remove("effects");
                data.remove("Potion");
                MapType potionContents = data.getTypeUtil().createEmptyMap();
                data.setMap("potion_contents", potionContents);
                if (color != null) {
                    potionContents.setGeneric("custom_color", color);
                }
                if (effects != null) {
                    potionContents.setGeneric("custom_effects", effects);
                }
                if (potion != null) {
                    potionContents.setGeneric("potion", potion);
                }
                return null;
            }
        });
    }

    private V3818() {
    }
}

