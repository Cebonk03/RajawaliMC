// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3683
{
    private static final int VERSION = 3683;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:tnt", new DataConverter<MapType, MapType>(3683) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                RenameHelper.renameSingle(data, "Fuse", "fuse");
                final MapType defaultState = data.getTypeUtil().createEmptyMap();
                data.setMap("block_state", defaultState);
                defaultState.setString("Name", "minecraft:tnt");
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addWalker(3683, "minecraft:tnt", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.BLOCK_STATE, new String[] { "block_state" }));
    }
    
    private V3683() {
    }
}
