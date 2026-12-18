/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.TypeUtil;

public final class V4297 {
    private static final int VERSION = 4297;
    private static transient /* synthetic */ String rSHmvnWCha = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.SAVED_DATA_TICKETS.addStructureConverter(new DataConverter<MapType, MapType>(4297){
            private static transient /* synthetic */ String RhyehnfeJZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType root, long sourceVersion, long toVersion) {
                MapType data = root.getMap("data");
                if (data == null) {
                    return null;
                }
                long[] forced = data.getLongs("Forced");
                if (forced == null) {
                    return null;
                }
                data.remove("Forced");
                TypeUtil<?> typeUtil = data.getTypeUtil();
                ListType tickets = typeUtil.createEmptyList();
                data.setList("tickets", tickets);
                for (long coordinate : forced) {
                    MapType ticket = typeUtil.createEmptyMap();
                    tickets.addMap(ticket);
                    ticket.setString("type", "minecraft:forced");
                    ticket.setInt("level", 31);
                    ticket.setLong("ticks_left", 0L);
                    ticket.setLong("chunk_pos", coordinate);
                }
                return null;
            }
        });
    }

    private V4297() {
    }
}

