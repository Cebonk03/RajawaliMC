// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4299
{
    private static final int VERSION = 4299;
    
    public static void register() {
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(4299) {
            private static final String[] AXOLOTL_VARIANT_LOOKUP;
            private static final Int2ObjectOpenHashMap<String> FISH_PATTERN_LOOKUP;
            
            private static String lookupAxolotl(final int index) {
                return (index >= 0 && index < V4299$1.AXOLOTL_VARIANT_LOOKUP.length) ? V4299$1.AXOLOTL_VARIANT_LOOKUP[index] : V4299$1.AXOLOTL_VARIANT_LOOKUP[0];
            }
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType components = data.getMap("components");
                if (components == null) {
                    return null;
                }
                final String string;
                final String id = string = data.getString("id");
                switch (string) {
                    case "minecraft:axolotl_bucket": {
                        final MapType bucketEntityData = components.getMap("minecraft:bucket_entity_data");
                        if (bucketEntityData == null) {
                            break;
                        }
                        final Number variant = bucketEntityData.getNumber("Variant");
                        if (variant == null) {
                            break;
                        }
                        bucketEntityData.remove("Variant");
                        components.setString("minecraft:axolotl/variant", lookupAxolotl(variant.intValue()));
                        break;
                    }
                    case "minecraft:salmon_bucket": {
                        final MapType bucketEntityData = components.getMap("minecraft:bucket_entity_data");
                        if (bucketEntityData == null) {
                            break;
                        }
                        final Object type = bucketEntityData.getGeneric("type");
                        if (type == null) {
                            break;
                        }
                        bucketEntityData.remove("type");
                        components.setGeneric("minecraft:salmon/size", type);
                        break;
                    }
                    case "minecraft:tropical_fish_bucket": {
                        final MapType bucketEntityData = components.getMap("minecraft:bucket_entity_data");
                        if (bucketEntityData == null) {
                            break;
                        }
                        final Number variantBoxed = bucketEntityData.getNumber("BucketVariantTag");
                        if (variantBoxed == null) {
                            break;
                        }
                        bucketEntityData.remove("BucketVariantTag");
                        final int variant2 = variantBoxed.intValue();
                        final String fishPattern = V4299$1.FISH_PATTERN_LOOKUP.get(variant2 & 0xFFFF);
                        final String baseColour = V3818.getBannerColour(variant2 >>> 16 & 0xFF);
                        final String patternColour = V3818.getBannerColour(variant2 >>> 24 & 0xFF);
                        components.setString("minecraft:tropical_fish/pattern", fishPattern);
                        components.setString("minecraft:tropical_fish/base_color", baseColour);
                        components.setString("minecraft:tropical_fish/pattern_color", patternColour);
                        break;
                    }
                    case "minecraft:painting": {
                        final MapType entityData = components.getMap("minecraft:entity_data");
                        if (entityData == null) {
                            break;
                        }
                        if (!"minecraft:painting".equals(entityData.getString("id"))) {
                            break;
                        }
                        final Object variant3 = entityData.getGeneric("variant");
                        if (variant3 != null) {
                            entityData.remove("variant");
                            components.setGeneric("minecraft:painting/variant", variant3);
                        }
                        if (entityData.size() == 1) {
                            components.remove("minecraft:entity_data");
                            break;
                        }
                        break;
                    }
                    default: {
                        return null;
                    }
                }
                return null;
            }
            
            static {
                AXOLOTL_VARIANT_LOOKUP = new String[] { "lucy", "wild", "gold", "cyan", "blue" };
                (FISH_PATTERN_LOOKUP = new Int2ObjectOpenHashMap<String>()).defaultReturnValue("kob");
                V4299$1.FISH_PATTERN_LOOKUP.put(1, "flopper");
                V4299$1.FISH_PATTERN_LOOKUP.put(256, "sunstreak");
                V4299$1.FISH_PATTERN_LOOKUP.put(257, "stripey");
                V4299$1.FISH_PATTERN_LOOKUP.put(512, "snooper");
                V4299$1.FISH_PATTERN_LOOKUP.put(513, "glitter");
                V4299$1.FISH_PATTERN_LOOKUP.put(768, "dasher");
                V4299$1.FISH_PATTERN_LOOKUP.put(769, "blockfish");
                V4299$1.FISH_PATTERN_LOOKUP.put(1024, "brinely");
                V4299$1.FISH_PATTERN_LOOKUP.put(1025, "betty");
                V4299$1.FISH_PATTERN_LOOKUP.put(1280, "spotty");
                V4299$1.FISH_PATTERN_LOOKUP.put(1281, "clayfish");
            }
        });
    }
    
    private V4299() {
    }
}
