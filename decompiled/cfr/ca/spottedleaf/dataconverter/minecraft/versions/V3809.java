/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;

public final class V3809 {
    private static final int VERSION = 3809;
    private static transient /* synthetic */ String fusQSEwoFL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        DataConverter<MapType, MapType> slotConverter = new DataConverter<MapType, MapType>(3809){
            private static transient /* synthetic */ String RmnPQhDjeU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                ListType items = data.getList("Items", ObjectType.MAP);
                if (items == null) {
                    return null;
                }
                int len = items.size();
                for (int i = 0; i < len; ++i) {
                    MapType item = items.getMap(i);
                    int slot = item.getInt("Slot", 2);
                    item.setByte("Slot", (byte)(slot - 2));
                }
                return null;
            }
        };
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:llama", slotConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:trader_llama", slotConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:mule", slotConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:donkey", slotConverter);
    }

    private V3809() {
    }
}

