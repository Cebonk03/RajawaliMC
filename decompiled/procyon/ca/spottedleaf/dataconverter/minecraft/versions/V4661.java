// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4661
{
    private static final int VERSION = 4661;
    
    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(4661) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                if (data.hasKey("showNowPlayingToast")) {
                    data.setString("musicToast", "false".equals(data.getString("showNowPlayingToast", "false")) ? "never" : "pause_and_toast");
                    data.remove("showNowPlayingToast");
                }
                return null;
            }
        });
    }
    
    private V4661() {
    }
}
