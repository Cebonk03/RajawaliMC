// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.minecraft.util.ComponentUtils;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V165
{
    private static final int VERSION = 165;
    
    public static void register() {
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(165) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                if (!"minecraft:written_book".equals(data.getString("id"))) {
                    return null;
                }
                final MapType tag = data.getMap("tag");
                if (tag == null) {
                    return null;
                }
                final ListType pages = tag.getList("pages", ObjectType.STRING);
                if (pages == null) {
                    return null;
                }
                for (int i = 0, len = pages.size(); i < len; ++i) {
                    final String page = pages.getString(i);
                    pages.setString(i, ComponentUtils.convertFromLenient(page));
                }
                return null;
            }
        });
    }
    
    private V165() {
    }
}
