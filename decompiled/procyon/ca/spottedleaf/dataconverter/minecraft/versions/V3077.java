// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3077
{
    private static final int VERSION = 3077;
    
    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(3077) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final boolean isLightOn = data.getBoolean("isLightOn");
                if (isLightOn) {
                    return null;
                }
                final ListType sections = data.getList("sections", ObjectType.MAP);
                if (sections == null) {
                    return null;
                }
                for (int i = 0, len = sections.size(); i < len; ++i) {
                    final MapType section = sections.getMap(i);
                    section.remove("BlockLight");
                    section.remove("SkyLight");
                }
                return null;
            }
        });
    }
    
    private V3077() {
    }
}
