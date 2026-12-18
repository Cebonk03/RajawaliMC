// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4293
{
    private static final int VERSION = 4293;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addStructureConverter(new DataConverter<MapType, MapType>(4293) {
            private static final float DEFAULT = 0.085f;
            private static final String[] ARMOR_SLOTS;
            private static final String[] HAND_SLOTS;
            
            private static void convertDropChances(final MapType root, final String srcPath, final String[] names, final MapType dst) {
                final ListType oldChances = root.getListUnchecked(srcPath);
                if (oldChances == null) {
                    return;
                }
                for (int i = 0, len = Math.min(oldChances.size(), names.length); i < len; ++i) {
                    final float chance = oldChances.getFloat(i, 0.085f);
                    if (chance != 0.085f) {
                        dst.setFloat(names[i], chance);
                    }
                }
            }
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType dropChances = data.getTypeUtil().createEmptyMap();
                convertDropChances(data, "ArmorDropChances", V4293$1.ARMOR_SLOTS, dropChances);
                convertDropChances(data, "HandDropChances", V4293$1.HAND_SLOTS, dropChances);
                data.remove("ArmorDropChances");
                data.remove("HandDropChances");
                final float body = data.getFloat("body_armor_drop_chance", 0.085f);
                data.remove("body_armor_drop_chance");
                if (body != 0.085f) {
                    dropChances.setFloat("body", body);
                }
                if (!dropChances.isEmpty()) {
                    data.setMap("drop_chances", dropChances);
                }
                return null;
            }
            
            static {
                ARMOR_SLOTS = new String[] { "feet", "legs", "chest", "head" };
                HAND_SLOTS = new String[] { "mainhand", "offhand" };
            }
        });
    }
    
    private V4293() {
    }
}
