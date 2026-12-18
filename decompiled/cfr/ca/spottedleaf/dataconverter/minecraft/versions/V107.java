/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V107 {
    private static final int VERSION = 107;
    private static transient /* synthetic */ String PSVorpJZEm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("Minecart", new DataConverter<MapType, MapType>(107){
            protected final String[] MINECART_IDS = new String[]{"MinecartRideable", "MinecartChest", "MinecartFurnace", "MinecartTNT", "MinecartSpawner", "MinecartHopper", "MinecartCommandBlock"};
            private static transient /* synthetic */ String mDNdJTvdPe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                String newId = "MinecartRideable";
                int type = data.getInt("Type");
                data.remove("Type");
                if (type >= 0 && type < this.MINECART_IDS.length) {
                    newId = this.MINECART_IDS[type];
                }
                data.setString("id", newId);
                return null;
            }
        });
    }

    private V107() {
    }
}

