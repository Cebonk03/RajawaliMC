/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4420 {
    private static final int VERSION = 4420;
    private static transient /* synthetic */ String jmPNWcguec = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:area_effect_cloud", new DataConverter<MapType, MapType>(4420){
            private static transient /* synthetic */ String bbEraTPtAt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                RenameHelper.renameSingle(data, "Particle", "custom_particle");
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addWalker(4420, "minecraft:area_effect_cloud", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.PARTICLE, "custom_particle"));
    }

    private V4420() {
    }
}

