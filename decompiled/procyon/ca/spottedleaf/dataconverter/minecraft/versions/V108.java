// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import com.mojang.logging.LogUtils;
import java.util.UUID;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import org.slf4j.Logger;

public final class V108
{
    private static final Logger LOGGER;
    private static final int VERSION = 108;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addStructureConverter(new DataConverter<MapType, MapType>(108) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String uuidString = data.getString("UUID");
                if (uuidString == null) {
                    return null;
                }
                data.remove("UUID");
                UUID uuid;
                try {
                    uuid = UUID.fromString(uuidString);
                }
                catch (final Exception ex) {
                    V108.LOGGER.warn("Failed to parse UUID for legacy entity (V108): " + uuidString, (Throwable)ex);
                    return null;
                }
                data.setLong("UUIDMost", uuid.getMostSignificantBits());
                data.setLong("UUIDLeast", uuid.getLeastSignificantBits());
                return null;
            }
        });
    }
    
    private V108() {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
