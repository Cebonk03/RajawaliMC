/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V2967 {
    private static final int VERSION = 2967;
    private static transient /* synthetic */ String oSFDHnuyMH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.WORLD_GEN_SETTINGS.addStructureConverter(new DataConverter<MapType, MapType>(2967){
            private static transient /* synthetic */ String HYpogFkXhX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType dimensions = data.getMap("dimensions");
                if (dimensions == null) {
                    return null;
                }
                for (String dimension : dimensions.keys()) {
                    MapType structures;
                    MapType settings;
                    MapType generator;
                    MapType dimensionData = dimensions.getMap(dimension);
                    if (dimensionData == null || (generator = dimensionData.getMap("generator")) == null || (settings = generator.getMap("settings")) == null || (structures = settings.getMap("structures")) == null) continue;
                    for (String structureKey : structures.keys()) {
                        structures.getMap(structureKey).setString("type", "minecraft:random_spread");
                    }
                    MapType stronghold = structures.getMap("stronghold");
                    stronghold.setString("type", "minecraft:concentric_rings");
                    structures.setMap("minecraft:stronghold", stronghold.copy());
                }
                return null;
            }
        });
    }

    private V2967() {
    }
}

