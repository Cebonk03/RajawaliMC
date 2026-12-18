/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.versions.V3807;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3459 {
    private static final int VERSION = 3459;
    private static transient /* synthetic */ String hlEJSPZfJP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.LEVEL.addStructureConverter(new DataConverter<MapType, MapType>(3459){
            private static transient /* synthetic */ String DIvReYchpq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                if (data.hasKey("DragonFight")) {
                    return null;
                }
                MapType dimensionData = data.getMap("DimensionData");
                if (dimensionData == null) {
                    return null;
                }
                MapType endData = dimensionData.getMap("1");
                if (endData != null) {
                    MapType dragonFight = endData.getMap("DragonFight", endData.getTypeUtil().createEmptyMap()).copy();
                    V3807.flattenBlockPos(dragonFight, "ExitPortalLocation");
                    data.setMap("DragonFight", dragonFight);
                }
                return null;
            }
        });
    }

    private V3459() {
    }
}

