/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V1904 {
    private static final int VERSION = 1904;
    private static transient /* synthetic */ String PNtuBuJuaO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:ocelot", new DataConverter<MapType, MapType>(1904){
            private static transient /* synthetic */ String tXpiSPvnVE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                int catType = data.getInt("CatType");
                if (catType == 0) {
                    String owner = data.getString("Owner");
                    String ownerUUID = data.getString("OwnerUUID");
                    if (owner != null && owner.length() > 0 || ownerUUID != null && ownerUUID.length() > 0) {
                        data.setBoolean("Trusting", true);
                    }
                } else if (catType > 0 && catType < 4) {
                    data.setString("id", "minecraft:cat");
                    data.setString("OwnerUUID", data.getString("OwnerUUID", ""));
                }
                return null;
            }
        });
    }

    private V1904() {
    }
}

