// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.Set;
import ca.spottedleaf.dataconverter.minecraft.converters.leveldat.ConverterRemoveFeatureFlag;
import java.util.Collection;
import java.util.HashSet;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4067
{
    private static final int VERSION = 4067;
    private static final BoatType[] BOAT_TYPES;
    
    private static void registerChestBoat(final String id) {
        MCTypeRegistry.ENTITY.addWalker(4067, id, new DataWalkerItemLists(new String[] { "Items" }));
    }
    
    public static void register() {
        registerChestBoat("minecraft:oak_chest_boat");
        registerChestBoat("minecraft:spruce_chest_boat");
        registerChestBoat("minecraft:birch_chest_boat");
        registerChestBoat("minecraft:jungle_chest_boat");
        registerChestBoat("minecraft:acacia_chest_boat");
        registerChestBoat("minecraft:cherry_chest_boat");
        registerChestBoat("minecraft:dark_oak_chest_boat");
        registerChestBoat("minecraft:mangrove_chest_boat");
        registerChestBoat("minecraft:bamboo_chest_raft");
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(4067) {
            private static final Map<String, String> BOAT_TYPES_BY_ITEM_ID;
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String id = data.getString("id");
                final String boatType = V4067$1.BOAT_TYPES_BY_ITEM_ID.get(id);
                if (boatType == null) {
                    return null;
                }
                final MapType components = data.getMap("components");
                if (components == null) {
                    return null;
                }
                final MapType entityData = components.getMap("minecraft:entity_data");
                if (entityData == null) {
                    return null;
                }
                entityData.setString("Type", boatType);
                return null;
            }
            
            static {
                BOAT_TYPES_BY_ITEM_ID = new HashMap<String, String>();
                final BoatType[] boat_TYPES = V4067.BOAT_TYPES;
                for (int length = boat_TYPES.length, i = 0; i < length; ++i) {
                    final BoatType boatType = boat_TYPES[i];
                    V4067$1.BOAT_TYPES_BY_ITEM_ID.put(boatType.name() + "_" + boatType.suffix(), boatType.name());
                    V4067$1.BOAT_TYPES_BY_ITEM_ID.put(boatType.name() + "_chest_" + boatType.suffix(), boatType.name());
                }
            }
        });
        MCTypeRegistry.ENTITY.addStructureConverter(new DataConverter<MapType, MapType>(4067) {
            private static final Map<String, String> NORMAL_REMAPPING;
            private static final Map<String, String> CHEST_REMAPPING;
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String id = data.getString("id");
                if (id == null) {
                    return null;
                }
                final boolean normalBoat = id.equals("minecraft:boat");
                final boolean chestBoat = id.equals("minecraft:chest_boat");
                if (!normalBoat && !chestBoat) {
                    return null;
                }
                final String type = data.getString("Type");
                data.remove("Type");
                if (normalBoat) {
                    data.setString("id", V4067$2.NORMAL_REMAPPING.getOrDefault(type, "minecraft:oak_boat"));
                }
                else {
                    data.setString("id", V4067$2.CHEST_REMAPPING.getOrDefault(type, "minecraft:oak_chest_boat"));
                }
                return null;
            }
            
            static {
                NORMAL_REMAPPING = new HashMap<String, String>(V4067.BOAT_TYPES.length);
                final BoatType[] boat_TYPES = V4067.BOAT_TYPES;
                for (int length = boat_TYPES.length, i = 0; i < length; ++i) {
                    final BoatType type = boat_TYPES[i];
                    V4067$2.NORMAL_REMAPPING.put(type.name(), type.name() + "_" + type.suffix());
                }
                CHEST_REMAPPING = new HashMap<String, String>(V4067.BOAT_TYPES.length);
                final BoatType[] boat_TYPES2 = V4067.BOAT_TYPES;
                for (int length2 = boat_TYPES2.length, j = 0; j < length2; ++j) {
                    final BoatType type = boat_TYPES2[j];
                    V4067$2.CHEST_REMAPPING.put(type.name(), type.name() + "_chest_" + type.suffix());
                }
            }
        });
        MCTypeRegistry.LIGHTWEIGHT_LEVEL.addStructureConverter(new ConverterRemoveFeatureFlag(4067, new HashSet<String>(Arrays.asList("minecraft:bundle"))));
    }
    
    private V4067() {
    }
    
    static {
        BOAT_TYPES = new BoatType[] { new BoatType("oak", "boat"), new BoatType("spruce", "boat"), new BoatType("birch", "boat"), new BoatType("jungle", "boat"), new BoatType("acacia", "boat"), new BoatType("cherry", "boat"), new BoatType("dark_oak", "boat"), new BoatType("mangrove", "boat"), new BoatType("bamboo", "raft") };
    }
    
    record BoatType(String name, String suffix) {}
}
