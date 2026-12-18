// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V701
{
    private static final int VERSION = 701;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("Skeleton", new DataConverter<MapType, MapType>(701) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final int type = data.getInt("SkeletonType");
                data.remove("SkeletonType");
                switch (type) {
                    case 1: {
                        data.setString("id", "WitherSkeleton");
                        break;
                    }
                    case 2: {
                        data.setString("id", "Stray");
                        break;
                    }
                }
                return null;
            }
        });
    }
    
    private V701() {
    }
}
