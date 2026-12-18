/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V703 {
    private static final int VERSION = 703;
    private static transient /* synthetic */ String PHrpFijMEX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("EntityHorse", new DataConverter<MapType, MapType>(703){
            private static transient /* synthetic */ String KnPUKPSzlr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                int type = data.getInt("Type");
                data.remove("Type");
                switch (type) {
                    default: {
                        data.setString("id", "Horse");
                        break;
                    }
                    case 1: {
                        data.setString("id", "Donkey");
                        break;
                    }
                    case 2: {
                        data.setString("id", "Mule");
                        break;
                    }
                    case 3: {
                        data.setString("id", "ZombieHorse");
                        break;
                    }
                    case 4: {
                        data.setString("id", "SkeletonHorse");
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addWalker(703, "Horse", new DataWalkerItems("ArmorItem", "SaddleItem"));
        MCTypeRegistry.ENTITY.addWalker(703, "Donkey", new DataWalkerItems("SaddleItem"));
        MCTypeRegistry.ENTITY.addWalker(703, "Donkey", new DataWalkerItemLists("Items"));
        MCTypeRegistry.ENTITY.addWalker(703, "Mule", new DataWalkerItems("SaddleItem"));
        MCTypeRegistry.ENTITY.addWalker(703, "Mule", new DataWalkerItemLists("Items"));
        MCTypeRegistry.ENTITY.addWalker(703, "ZombieHorse", new DataWalkerItems("SaddleItem"));
        MCTypeRegistry.ENTITY.addWalker(703, "SkeletonHorse", new DataWalkerItems("SaddleItem"));
    }

    private V703() {
    }
}

