/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3683 {
    private static final int VERSION = 3683;
    private static transient /* synthetic */ String EgNGHVupYn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:tnt", new DataConverter<MapType, MapType>(3683){
            private static transient /* synthetic */ String TrERZbhaMO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                RenameHelper.renameSingle(data, "Fuse", "fuse");
                MapType defaultState = data.getTypeUtil().createEmptyMap();
                data.setMap("block_state", defaultState);
                defaultState.setString("Name", "minecraft:tnt");
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addWalker(3683, "minecraft:tnt", new DataWalkerTypePaths<MapType, MapType>(MCTypeRegistry.BLOCK_STATE, "block_state"));
    }

    private V3683() {
    }
}

