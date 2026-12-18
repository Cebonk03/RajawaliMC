// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.concurrent.ThreadLocalRandom;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;

public final class V502
{
    private static final int VERSION = 502;
    
    public static void register() {
        ConverterAbstractItemRename.register(502, name -> "minecraft:cooked_fished".equals(name) ? "minecraft:cooked_fish" : null);
        MCTypeRegistry.ENTITY.addConverterForId("Zombie", new DataConverter<MapType, MapType>(502) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                if (!data.getBoolean("IsVillager")) {
                    return null;
                }
                data.remove("IsVillager");
                if (data.hasKey("ZombieType")) {
                    return null;
                }
                int type = data.getInt("VillagerProfession", -1);
                if (type < 0 || type >= 6) {
                    type = ThreadLocalRandom.current().nextInt(6);
                }
                data.setInt("ZombieType", type);
                return null;
            }
        });
    }
    
    private V502() {
    }
}
