/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V2538 {
    private static final int VERSION = 2538;
    private static final String[] MERGE_KEYS = new String[]{"RandomSeed", "generatorName", "generatorOptions", "generatorVersion", "legacy_custom_options", "MapFeatures", "BonusChest"};
    private static transient /* synthetic */ String LNxXicOEDU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.LEVEL.addStructureConverter(new DataConverter<MapType, MapType>(2538){
            private static transient /* synthetic */ String dIEyuTziZS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType worldGenSettings = data.getOrCreateMap("WorldGenSettings");
                for (String key : MERGE_KEYS) {
                    Object value = data.getGeneric(key);
                    if (value == null) continue;
                    data.remove(key);
                    worldGenSettings.setGeneric(key, value);
                }
                return null;
            }
        });
    }

    private V2538() {
    }
}

