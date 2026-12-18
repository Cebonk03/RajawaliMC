/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.Types;

public final class V2505 {
    private static final int VERSION = 2505;
    private static transient /* synthetic */ String puXnstGExD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:villager", new DataConverter<MapType, MapType>(2505){
            private static transient /* synthetic */ String pZqYAUcNes = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType brain = data.getMap("Brain");
                if (brain == null) {
                    return null;
                }
                MapType memories = brain.getMap("memories");
                if (memories == null) {
                    return null;
                }
                for (String key : memories.keys()) {
                    Object value = memories.getGeneric(key);
                    MapType wrapped = Types.NBT.createEmptyMap();
                    wrapped.setGeneric("value", value);
                    memories.setMap(key, wrapped);
                }
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addWalker(2505, "minecraft:piglin", new DataWalkerItemLists("Inventory"));
    }

    private V2505() {
    }
}

