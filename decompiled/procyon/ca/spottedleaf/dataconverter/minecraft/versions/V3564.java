// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.minecraft.util.ComponentUtils;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;

public final class V3564
{
    private static final int VERSION = 3564;
    
    public static void register() {
        final DataConverter<MapType, MapType> converter = new DataConverter<MapType, MapType>(3564) {
            private static final String[] LEGACY_FIELDS;
            
            private static void updateText(final MapType text) {
                if (text == null) {
                    return;
                }
                if (text.getBoolean("_filtered_correct", false)) {
                    text.remove("_filtered_correct");
                    return;
                }
                final ListType filteredMessages = text.getList("filtered_messages", ObjectType.STRING);
                if (filteredMessages == null || filteredMessages.size() == 0) {
                    return;
                }
                final ListType messages = text.getList("messages", ObjectType.STRING);
                final ListType newFilteredList = filteredMessages.getTypeUtil().createEmptyList();
                boolean newFilteredIsEmpty = true;
                for (int i = 0, len = filteredMessages.size(); i < len; ++i) {
                    final String filtered = filteredMessages.getString(i);
                    final String message = (messages != null && i < messages.size()) ? messages.getString(i) : ComponentUtils.EMPTY;
                    final String newFiltered = ComponentUtils.EMPTY.equals(filtered) ? message : filtered;
                    newFilteredList.addString(newFiltered);
                    newFilteredIsEmpty = (newFilteredIsEmpty && ComponentUtils.EMPTY.equals(newFiltered));
                }
                if (newFilteredIsEmpty) {
                    text.remove("filtered_messages");
                }
                else {
                    text.setList("filtered_messages", newFilteredList);
                }
            }
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                updateText(data.getMap("front_text"));
                updateText(data.getMap("back_text"));
                for (final String toRemove : V3564$1.LEGACY_FIELDS) {
                    data.remove(toRemove);
                }
                return null;
            }
            
            static {
                LEGACY_FIELDS = new String[] { "Text1", "Text2", "Text3", "Text4", "FilteredText1", "FilteredText2", "FilteredText3", "FilteredText4", "Color", "GlowingText" };
            }
        };
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:sign", converter);
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:hanging_sign", converter);
    }
    
    private V3564() {
    }
}
