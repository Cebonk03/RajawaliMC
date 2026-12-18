// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3451
{
    private static final int VERSION = 3451;
    
    public static void removeLight(final MapType data) {
        data.remove("isLightOn");
        final ListType sections = data.getList("sections", ObjectType.MAP);
        if (sections == null) {
            return;
        }
        for (int i = 0, len = sections.size(); i < len; ++i) {
            final MapType section = sections.getMap(i);
            section.remove("BlockLight");
            section.remove("SkyLight");
        }
    }
    
    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(3451) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V3451.removeLight(data);
                return null;
            }
        });
    }
    
    private V3451() {
    }
}
