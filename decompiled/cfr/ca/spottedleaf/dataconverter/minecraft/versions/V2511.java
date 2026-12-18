/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.Types;

public final class V2511 {
    private static final int VERSION = 2511;
    private static transient /* synthetic */ String XTNfzkIcjj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static int[] createUUIDArray(long most, long least) {
        return new int[]{(int)(most >>> 32), (int)most, (int)(least >>> 32), (int)least};
    }

    private static void setUUID(MapType data, long most, long least) {
        if (most != 0L && least != 0L) {
            data.setInts("OwnerUUID", V2511.createUUIDArray(most, least));
        }
    }

    public static void register() {
        DataConverter<MapType, MapType> throwableConverter = new DataConverter<MapType, MapType>(2511){
            private static transient /* synthetic */ String ATEhCTrsmc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType owner = data.getMap("owner");
                data.remove("owner");
                if (owner == null) {
                    return null;
                }
                V2511.setUUID(data, owner.getLong("M"), owner.getLong("L"));
                return null;
            }
        };
        DataConverter<MapType, MapType> potionConverter = new DataConverter<MapType, MapType>(2511){
            private static transient /* synthetic */ String ZbRalbTkxK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType potion = data.getMap("Potion");
                data.remove("Potion");
                data.setMap("Item", potion == null ? Types.NBT.createEmptyMap() : potion);
                return null;
            }
        };
        DataConverter<MapType, MapType> llamaSpitConverter = new DataConverter<MapType, MapType>(2511){
            private static transient /* synthetic */ String DNbkzRLqSW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType owner = data.getMap("Owner");
                data.remove("Owner");
                if (owner == null) {
                    return null;
                }
                V2511.setUUID(data, owner.getLong("OwnerUUIDMost"), owner.getLong("OwnerUUIDLeast"));
                return null;
            }
        };
        DataConverter<MapType, MapType> arrowConverter = new DataConverter<MapType, MapType>(2511){
            private static transient /* synthetic */ String wBXQdTpWex = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V2511.setUUID(data, data.getLong("OwnerUUIDMost"), data.getLong("OwnerUUIDLeast"));
                data.remove("OwnerUUIDMost");
                data.remove("OwnerUUIDLeast");
                return null;
            }
        };
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:egg", throwableConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:ender_pearl", throwableConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:experience_bottle", throwableConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:snowball", throwableConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:potion", throwableConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:potion", potionConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:llama_spit", llamaSpitConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:arrow", arrowConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:spectral_arrow", arrowConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:trident", arrowConverter);
        MCTypeRegistry.ENTITY.addWalker(2511, "minecraft:potion", new DataWalkerItems("Item"));
    }

    private V2511() {
    }
}

