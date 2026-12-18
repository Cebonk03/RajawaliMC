// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3108
{
    private static final int VERSION = 3108;
    
    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(3108) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType context = data.getMap("__context");
                if ("minecraft:overworld".equals((context == null) ? null : context.getString("dimension"))) {
                    return null;
                }
                data.remove("blending_data");
                return null;
            }
        });
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(3108) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType tag = data.getMap("tag");
                if (tag == null) {
                    return null;
                }
                final ListType enchants = tag.getList("Enchantments", ObjectType.MAP);
                if (enchants != null) {
                    for (int itr = 0, len = enchants.size(); itr < len; ++itr) {
                        final MapType enchant = enchants.getMap(itr);
                        if (enchant.getString("id").equals("null")) {
                            enchant.setString("id", "glow:glow");
                        }
                    }
                }
                return null;
            }
        });
    }
    
    private V3108() {
    }
}
