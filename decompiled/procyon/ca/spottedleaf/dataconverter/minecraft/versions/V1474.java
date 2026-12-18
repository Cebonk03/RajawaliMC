// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V1474
{
    private static final int VERSION = 1474;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:shulker", new DataConverter<MapType, MapType>(1474) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                if (data.getInt("Color") == 10) {
                    data.setByte("Color", (byte)16);
                }
                return null;
            }
        });
        ConverterAbstractBlockRename.register(1474, old -> "minecraft:purple_shulker_box".equals(old) ? "minecraft:shulker_box" : null);
        ConverterAbstractItemRename.register(1474, old -> "minecraft:purple_shulker_box".equals(old) ? "minecraft:shulker_box" : null);
    }
    
    private V1474() {
    }
}
