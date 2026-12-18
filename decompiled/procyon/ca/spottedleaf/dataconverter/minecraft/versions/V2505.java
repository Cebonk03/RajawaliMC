// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import java.util.Iterator;
import ca.spottedleaf.dataconverter.types.Types;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V2505
{
    private static final int VERSION = 2505;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:villager", new DataConverter<MapType, MapType>(2505) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType brain = data.getMap("Brain");
                if (brain == null) {
                    return null;
                }
                final MapType memories = brain.getMap("memories");
                if (memories == null) {
                    return null;
                }
                for (final String key : memories.keys()) {
                    final Object value = memories.getGeneric(key);
                    final MapType wrapped = Types.NBT.createEmptyMap();
                    wrapped.setGeneric("value", value);
                    memories.setMap(key, wrapped);
                }
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addWalker(2505, "minecraft:piglin", new DataWalkerItemLists(new String[] { "Inventory" }));
    }
    
    private V2505() {
    }
}
