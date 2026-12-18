// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V703
{
    private static final int VERSION = 703;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("EntityHorse", new DataConverter<MapType, MapType>(703) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final int type = data.getInt("Type");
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
                        break;
                    }
                }
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addWalker(703, "Horse", new DataWalkerItems(new String[] { "ArmorItem", "SaddleItem" }));
        MCTypeRegistry.ENTITY.addWalker(703, "Donkey", new DataWalkerItems(new String[] { "SaddleItem" }));
        MCTypeRegistry.ENTITY.addWalker(703, "Donkey", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(703, "Mule", new DataWalkerItems(new String[] { "SaddleItem" }));
        MCTypeRegistry.ENTITY.addWalker(703, "Mule", new DataWalkerItemLists(new String[] { "Items" }));
        MCTypeRegistry.ENTITY.addWalker(703, "ZombieHorse", new DataWalkerItems(new String[] { "SaddleItem" }));
        MCTypeRegistry.ENTITY.addWalker(703, "SkeletonHorse", new DataWalkerItems(new String[] { "SaddleItem" }));
    }
    
    private V703() {
    }
}
