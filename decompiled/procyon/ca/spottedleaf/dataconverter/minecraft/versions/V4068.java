// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import com.google.common.escape.Escapers;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.TypeUtil;
import ca.spottedleaf.dataconverter.types.MapType;
import com.google.common.escape.Escaper;

public final class V4068
{
    public static final Escaper ESCAPER;
    private static final int VERSION = 4068;
    
    private static void convertLock(final MapType root, final String srcPath, final String dstPath) {
        if (root == null) {
            return;
        }
        final Object lockGeneric = root.getGeneric(srcPath);
        if (lockGeneric == null) {
            return;
        }
        final TypeUtil<?> typeUtil = root.getTypeUtil();
        root.remove(srcPath);
        if (lockGeneric instanceof final String lock) {
            if (!lock.isEmpty()) {
                final MapType newLock = typeUtil.createEmptyMap();
                root.setMap(dstPath, newLock);
                final MapType lockComponents = typeUtil.createEmptyMap();
                newLock.setMap("components", lockComponents);
                lockComponents.setString("minecraft:custom_name", V4068.ESCAPER.escape(lock));
            }
        }
    }
    
    public static void register() {
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(4068) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType components = data.getMap("components");
                if (components == null) {
                    return null;
                }
                V4068.convertLock(components, "minecraft:lock", "minecraft:lock");
                return null;
            }
        });
        MCTypeRegistry.TILE_ENTITY.addStructureConverter(new DataConverter<MapType, MapType>(4068) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V4068.convertLock(data, "Lock", "lock");
                return null;
            }
        });
    }
    
    private V4068() {
    }
    
    static {
        ESCAPER = Escapers.builder().addEscape('\"', "\\\"").addEscape('\\', "\\\\").build();
    }
}
