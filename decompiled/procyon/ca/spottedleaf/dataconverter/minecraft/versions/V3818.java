// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.itemstack.ConverterItemStackToDataComponents;
import ca.spottedleaf.dataconverter.types.TypeUtil;
import ca.spottedleaf.dataconverter.minecraft.converters.particle.ConverterParticleToNBT;
import ca.spottedleaf.dataconverter.types.Types;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import java.util.HashMap;
import java.util.Map;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.types.ListType;
import java.util.Iterator;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3818
{
    private static final int VERSION = 3818;
    private static final String[] BANNER_COLOURS;
    
    public static String getBannerColour(final int id) {
        return (id >= 0 && id < V3818.BANNER_COLOURS.length) ? V3818.BANNER_COLOURS[id] : V3818.BANNER_COLOURS[0];
    }
    
    public static void register() {
        MCTypeRegistry.HOTBAR.addStructureConverter(new DataConverter<MapType, MapType>(3818) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                for (final String key : data.keys()) {
                    final ListType itemList = data.getList(key, ObjectType.MAP);
                    if (itemList != null) {
                        for (int i = 0, len = itemList.size(); i < len; ++i) {
                            final MapType item = itemList.getMap(i);
                            final String id = item.getString("id");
                            final int count = item.getInt("Count");
                            if ("minecraft:air".equals(id) || count <= 0) {
                                itemList.setMap(i, item.getTypeUtil().createEmptyMap());
                            }
                        }
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:beehive", new DataConverter<MapType, MapType>(3818) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                RenameHelper.renameSingle(data, "Bees", "bees");
                final ListType bees = data.getList("bees", ObjectType.MAP);
                if (bees != null) {
                    for (int i = 0, len = bees.size(); i < len; ++i) {
                        final MapType bee = bees.getMap(i);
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
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:banner", new DataConverter<MapType, MapType>(3818, 1) {
            private static final Map<String, String> PATTERN_UPDATE;
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final ListType patterns = data.getList("Patterns", ObjectType.MAP);
                if (patterns != null) {
                    for (int i = 0, len = patterns.size(); i < len; ++i) {
                        final MapType pattern = patterns.getMap(i);
                        final String patternName = pattern.getString("Pattern");
                        if (patternName != null) {
                            final String renamed = V3818$3.PATTERN_UPDATE.get(patternName);
                            if (renamed != null) {
                                pattern.setString("Pattern", renamed);
                            }
                        }
                        RenameHelper.renameSingle(pattern, "Pattern", "pattern");
                        final String newColour = V3818.getBannerColour(pattern.getInt("Color"));
                        pattern.setString("Color", newColour);
                        RenameHelper.renameSingle(pattern, "Color", "color");
                    }
                }
                RenameHelper.renameSingle(data, "Patterns", "patterns");
                return null;
            }
            
            static {
                (PATTERN_UPDATE = new HashMap<String, String>()).put("b", "minecraft:base");
                V3818$3.PATTERN_UPDATE.put("bl", "minecraft:square_bottom_left");
                V3818$3.PATTERN_UPDATE.put("br", "minecraft:square_bottom_right");
                V3818$3.PATTERN_UPDATE.put("tl", "minecraft:square_top_left");
                V3818$3.PATTERN_UPDATE.put("tr", "minecraft:square_top_right");
                V3818$3.PATTERN_UPDATE.put("bs", "minecraft:stripe_bottom");
                V3818$3.PATTERN_UPDATE.put("ts", "minecraft:stripe_top");
                V3818$3.PATTERN_UPDATE.put("ls", "minecraft:stripe_left");
                V3818$3.PATTERN_UPDATE.put("rs", "minecraft:stripe_right");
                V3818$3.PATTERN_UPDATE.put("cs", "minecraft:stripe_center");
                V3818$3.PATTERN_UPDATE.put("ms", "minecraft:stripe_middle");
                V3818$3.PATTERN_UPDATE.put("drs", "minecraft:stripe_downright");
                V3818$3.PATTERN_UPDATE.put("dls", "minecraft:stripe_downleft");
                V3818$3.PATTERN_UPDATE.put("ss", "minecraft:small_stripes");
                V3818$3.PATTERN_UPDATE.put("cr", "minecraft:cross");
                V3818$3.PATTERN_UPDATE.put("sc", "minecraft:straight_cross");
                V3818$3.PATTERN_UPDATE.put("bt", "minecraft:triangle_bottom");
                V3818$3.PATTERN_UPDATE.put("tt", "minecraft:triangle_top");
                V3818$3.PATTERN_UPDATE.put("bts", "minecraft:triangles_bottom");
                V3818$3.PATTERN_UPDATE.put("tts", "minecraft:triangles_top");
                V3818$3.PATTERN_UPDATE.put("ld", "minecraft:diagonal_left");
                V3818$3.PATTERN_UPDATE.put("rd", "minecraft:diagonal_up_right");
                V3818$3.PATTERN_UPDATE.put("lud", "minecraft:diagonal_up_left");
                V3818$3.PATTERN_UPDATE.put("rud", "minecraft:diagonal_right");
                V3818$3.PATTERN_UPDATE.put("mc", "minecraft:circle");
                V3818$3.PATTERN_UPDATE.put("mr", "minecraft:rhombus");
                V3818$3.PATTERN_UPDATE.put("vh", "minecraft:half_vertical");
                V3818$3.PATTERN_UPDATE.put("hh", "minecraft:half_horizontal");
                V3818$3.PATTERN_UPDATE.put("vhr", "minecraft:half_vertical_right");
                V3818$3.PATTERN_UPDATE.put("hhb", "minecraft:half_horizontal_bottom");
                V3818$3.PATTERN_UPDATE.put("bo", "minecraft:border");
                V3818$3.PATTERN_UPDATE.put("cbo", "minecraft:curly_border");
                V3818$3.PATTERN_UPDATE.put("gra", "minecraft:gradient");
                V3818$3.PATTERN_UPDATE.put("gru", "minecraft:gradient_up");
                V3818$3.PATTERN_UPDATE.put("bri", "minecraft:bricks");
                V3818$3.PATTERN_UPDATE.put("glb", "minecraft:globe");
                V3818$3.PATTERN_UPDATE.put("cre", "minecraft:creeper");
                V3818$3.PATTERN_UPDATE.put("sku", "minecraft:skull");
                V3818$3.PATTERN_UPDATE.put("flo", "minecraft:flower");
                V3818$3.PATTERN_UPDATE.put("moj", "minecraft:mojang");
                V3818$3.PATTERN_UPDATE.put("pig", "minecraft:piglin");
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:arrow", new DataConverter<MapType, MapType>(3818, 2) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final Object potion = data.getGeneric("Potion");
                final Object customPotionEffects = data.getGeneric("custom_potion_effects");
                final Object color = data.getGeneric("Color");
                if (potion == null && customPotionEffects == null && color == null) {
                    return null;
                }
                data.remove("Potion");
                data.remove("custom_potion_effects");
                data.remove("Color");
                final MapType item = data.getMap("item");
                if (item == null) {
                    return null;
                }
                final MapType tag = item.getOrCreateMap("tag");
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
        MCTypeRegistry.DATA_COMPONENTS.addStructureWalker(3818, 3, new DataWalker<MapType>() {
            private static void walkBlockPredicates(final MapType root, final long fromVersion, final long toVersion) {
                if (root.hasKey("blocks", ObjectType.STRING)) {
                    WalkerUtils.convert(MCTypeRegistry.BLOCK_NAME, root, "blocks", fromVersion, toVersion);
                }
                else if (root.hasKey("blocks", ObjectType.LIST)) {
                    WalkerUtils.convertList(MCTypeRegistry.BLOCK_NAME, root, "blocks", fromVersion, toVersion);
                }
            }
            
            @Override
            public MapType walk(final MapType root, final long fromVersion, final long toVersion) {
                WalkerUtils.convertListPath(MCTypeRegistry.ENTITY, root, "minecraft:bees", "entity_data", fromVersion, toVersion);
                WalkerUtils.convert(MCTypeRegistry.TILE_ENTITY, root, "minecraft:block_entity_data", fromVersion, toVersion);
                WalkerUtils.convertList(MCTypeRegistry.ITEM_STACK, root, "minecraft:bundle_contents", fromVersion, toVersion);
                final MapType canBreak = root.getMap("minecraft:can_break");
                if (canBreak != null) {
                    final ListType predicates = canBreak.getList("predicates", ObjectType.MAP);
                    if (predicates != null) {
                        for (int i = 0, len = predicates.size(); i < len; ++i) {
                            walkBlockPredicates(predicates.getMap(i), fromVersion, toVersion);
                        }
                    }
                    walkBlockPredicates(canBreak, fromVersion, toVersion);
                }
                final MapType canPlaceOn = root.getMap("minecraft:can_place_on");
                if (canPlaceOn != null) {
                    final ListType predicates2 = canPlaceOn.getList("predicates", ObjectType.MAP);
                    if (predicates2 != null) {
                        for (int j = 0, len2 = predicates2.size(); j < len2; ++j) {
                            walkBlockPredicates(predicates2.getMap(j), fromVersion, toVersion);
                        }
                    }
                    walkBlockPredicates(canPlaceOn, fromVersion, toVersion);
                }
                WalkerUtils.convertList(MCTypeRegistry.ITEM_STACK, root, "minecraft:charged_projectiles", fromVersion, toVersion);
                WalkerUtils.convertListPath(MCTypeRegistry.ITEM_STACK, root, "minecraft:container", "item", fromVersion, toVersion);
                WalkerUtils.convert(MCTypeRegistry.ENTITY, root, "minecraft:entity_data", fromVersion, toVersion);
                WalkerUtils.convertList(MCTypeRegistry.ITEM_NAME, root, "minecraft:pot_decorations", fromVersion, toVersion);
                WalkerUtils.convert(MCTypeRegistry.ITEM_STACK, root.getMap("minecraft:food"), "using_converts_to", fromVersion, toVersion);
                WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, root, "minecraft:custom_name", fromVersion, toVersion);
                WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, root, "minecraft:item_name", fromVersion, toVersion);
                WalkerUtils.convertList(MCTypeRegistry.TEXT_COMPONENT, root, "minecraft:lore", fromVersion, toVersion);
                final MapType writtenBookContent = root.getMap("minecraft:written_book_content");
                if (writtenBookContent != null) {
                    final ListType pages = writtenBookContent.getListUnchecked("pages");
                    if (pages != null) {
                        for (int k = 0, len3 = pages.size(); k < len3; ++k) {
                            final Object pageGeneric = pages.getGeneric(k);
                            if (pageGeneric instanceof final String string) {
                                final Object convertedGeneric = MCTypeRegistry.TEXT_COMPONENT.convert(string, fromVersion, toVersion);
                                if (convertedGeneric != null) {
                                    pages.setGeneric(k, convertedGeneric);
                                }
                            }
                            else if (pageGeneric instanceof final MapType mapType) {
                                WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, mapType, "raw", fromVersion, toVersion);
                                WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, mapType, "filtered", fromVersion, toVersion);
                            }
                        }
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.PARTICLE.addStructureConverter(new DataConverter<Object, Object>(3818, 4) {
            @Override
            public MapType convert(final Object input, final long sourceVersion, final long toVersion) {
                if (input instanceof final String flat) {
                    return ConverterParticleToNBT.convert(flat, Types.NBT);
                }
                return null;
            }
        });
        MCTypeRegistry.PARTICLE.addStructureWalker(3818, 4, (input, fromVersion, toVersion) -> {
            if (!(input instanceof MapType)) {
                return null;
            }
            else {
                final MapType root2 = (MapType)input;
                WalkerUtils.convert(MCTypeRegistry.ITEM_STACK, root2, "item", fromVersion, toVersion);
                WalkerUtils.convert(MCTypeRegistry.BLOCK_STATE, root2, "block_state", fromVersion, toVersion);
                return null;
            }
        });
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(3818, 5) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                return ConverterItemStackToDataComponents.convertItem(data);
            }
        });
        MCTypeRegistry.ITEM_STACK.addStructureWalker(3818, 5, (root, fromVersion, toVersion) -> {
            WalkerUtils.convert(MCTypeRegistry.ITEM_NAME, root, "id", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.DATA_COMPONENTS, root, "components", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:area_effect_cloud", new DataConverter<MapType, MapType>(3818, 6) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final Object color = data.getGeneric("Color");
                final Object effects = data.getGeneric("effects");
                final Object potion = data.getGeneric("Potion");
                if (color == null && effects == null && potion == null) {
                    return null;
                }
                data.remove("Color");
                data.remove("effects");
                data.remove("Potion");
                final MapType potionContents = data.getTypeUtil().createEmptyMap();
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
    
    static {
        BANNER_COLOURS = new String[] { "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black" };
    }
}
