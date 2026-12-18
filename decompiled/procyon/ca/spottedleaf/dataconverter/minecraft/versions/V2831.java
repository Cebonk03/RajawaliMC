// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.Types;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V2831
{
    private static final int VERSION = 2831;
    
    public static void register() {
        MCTypeRegistry.UNTAGGED_SPAWNER.addStructureWalker(2831, (root, fromVersion, toVersion) -> {
            WalkerUtils.convertListPath(MCTypeRegistry.ENTITY, root, "SpawnPotentials", "data", "entity", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.ENTITY, root.getMap("SpawnData"), "entity", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.UNTAGGED_SPAWNER.addStructureConverter(new DataConverter<MapType, MapType>(2831) {
            @Override
            public MapType convert(final MapType root, final long sourceVersion, final long toVersion) {
                final MapType spawnData = root.getMap("SpawnData");
                if (spawnData != null) {
                    final MapType wrapped = Types.NBT.createEmptyMap();
                    root.setMap("SpawnData", wrapped);
                    wrapped.setMap("entity", spawnData);
                }
                final ListType spawnPotentials = root.getList("SpawnPotentials", ObjectType.MAP);
                if (spawnPotentials != null) {
                    for (int i = 0, len = spawnPotentials.size(); i < len; ++i) {
                        final MapType spawnPotential = spawnPotentials.getMap(i);
                        final MapType entity = spawnPotential.getMap("Entity");
                        final int weight = spawnPotential.getInt("Weight", 1);
                        spawnPotential.remove("Entity");
                        spawnPotential.remove("Weight");
                        spawnPotential.setInt("weight", weight);
                        final MapType data = Types.NBT.createEmptyMap();
                        spawnPotential.setMap("data", data);
                        data.setMap("entity", entity);
                    }
                }
                return null;
            }
        });
    }
    
    private V2831() {
    }
}
