// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V2538
{
    private static final int VERSION = 2538;
    private static final String[] MERGE_KEYS;
    
    public static void register() {
        MCTypeRegistry.LEVEL.addStructureConverter(new DataConverter<MapType, MapType>(2538) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType worldGenSettings = data.getOrCreateMap("WorldGenSettings");
                for (final String key : V2538.MERGE_KEYS) {
                    final Object value = data.getGeneric(key);
                    if (value != null) {
                        data.remove(key);
                        worldGenSettings.setGeneric(key, value);
                    }
                }
                return null;
            }
        });
    }
    
    private V2538() {
    }
    
    static {
        MERGE_KEYS = new String[] { "RandomSeed", "generatorName", "generatorOptions", "generatorVersion", "legacy_custom_options", "MapFeatures", "BonusChest" };
    }
}
