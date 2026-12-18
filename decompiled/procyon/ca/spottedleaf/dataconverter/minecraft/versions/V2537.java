// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V2537
{
    private static final int VERSION = 2537;
    
    private static void convertDimension(final MapType data, final String path) {
        if (data == null) {
            return;
        }
        final Number dimension = data.getNumber(path);
        if (dimension == null) {
            return;
        }
        String newDimension = null;
        switch (dimension.intValue()) {
            case -1: {
                newDimension = "minecraft:the_nether";
                break;
            }
            case 1: {
                newDimension = "minecraft:the_end";
                break;
            }
            default: {
                newDimension = "minecraft:overworld";
                break;
            }
        }
        data.setString(path, newDimension);
    }
    
    public static void register() {
        MCTypeRegistry.PLAYER.addStructureConverter(new DataConverter<MapType, MapType>(2537) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V2537.convertDimension(data, "Dimension");
                return null;
            }
        });
        MCTypeRegistry.SAVED_DATA_MAP_DATA.addStructureConverter(new DataConverter<MapType, MapType>(2537) {
            @Override
            public MapType convert(final MapType root, final long sourceVersion, final long toVersion) {
                V2537.convertDimension(root.getMap("data"), "dimension");
                return null;
            }
        });
    }
    
    private V2537() {
    }
}
