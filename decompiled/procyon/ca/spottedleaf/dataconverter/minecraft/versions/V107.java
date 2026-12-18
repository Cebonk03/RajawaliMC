// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V107
{
    private static final int VERSION = 107;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("Minecart", new DataConverter<MapType, MapType>(107) {
            protected final String[] MINECART_IDS = { "MinecartRideable", "MinecartChest", "MinecartFurnace", "MinecartTNT", "MinecartSpawner", "MinecartHopper", "MinecartCommandBlock" };
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                String newId = "MinecartRideable";
                final int type = data.getInt("Type");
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
