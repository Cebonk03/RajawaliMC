/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;

public final class V2211 {
    private static final int VERSION = 2211;
    private static transient /* synthetic */ String dFLBFlYoou = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.STRUCTURE_FEATURE.addStructureConverter(new DataConverter<MapType, MapType>(2211){
            private static transient /* synthetic */ String rOFypqTPgO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                if (!data.hasKey("references", ObjectType.NUMBER)) {
                    return null;
                }
                int references = data.getInt("references");
                if (references <= 0) {
                    data.setInt("references", 1);
                }
                return null;
            }
        });
    }

    private V2211() {
    }
}

