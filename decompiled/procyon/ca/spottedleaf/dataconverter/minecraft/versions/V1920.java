// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V1920
{
    private static final int VERSION = 1920;
    
    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(1920) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType level = data.getMap("Level");
                if (level == null) {
                    return null;
                }
                final MapType structures = level.getMap("Structures");
                if (structures == null) {
                    return null;
                }
                final MapType starts = structures.getMap("Starts");
                if (starts != null) {
                    final MapType village = starts.getMap("New_Village");
                    if (village != null) {
                        starts.remove("New_Village");
                        starts.setMap("Village", village);
                    }
                    else {
                        starts.remove("Village");
                    }
                }
                final MapType references = structures.getMap("References");
                if (references != null) {
                    final MapType newVillage = references.getMap("New_Village");
                    if (newVillage == null) {
                        references.remove("Village");
                    }
                    else {
                        references.remove("New_Village");
                        references.setMap("Village", newVillage);
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.STRUCTURE_FEATURE.addStructureConverter(new DataConverter<MapType, MapType>(1920) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String id = data.getString("id");
                if ("minecraft:new_village".equals(NamespaceUtil.correctNamespace(id))) {
                    data.setString("id", "minecraft:village");
                }
                return null;
            }
        });
        MCTypeRegistry.TILE_ENTITY.addWalker(1920, "minecraft:campfire", new DataWalkerItemLists(new String[] { "Items" }));
    }
    
    private V1920() {
    }
}
