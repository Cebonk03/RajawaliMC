// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.Types;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;

public final class V1918
{
    private static final int VERSION = 1918;
    
    private static String getProfessionString(final int professionId, final int careerId) {
        if (professionId == 0) {
            if (careerId == 2) {
                return "minecraft:fisherman";
            }
            if (careerId == 3) {
                return "minecraft:shepherd";
            }
            return (careerId == 4) ? "minecraft:fletcher" : "minecraft:farmer";
        }
        else {
            if (professionId == 1) {
                return (careerId == 2) ? "minecraft:cartographer" : "minecraft:librarian";
            }
            if (professionId == 2) {
                return "minecraft:cleric";
            }
            if (professionId == 3) {
                if (careerId == 2) {
                    return "minecraft:weaponsmith";
                }
                return (careerId == 3) ? "minecraft:toolsmith" : "minecraft:armorer";
            }
            else {
                if (professionId == 4) {
                    return (careerId == 2) ? "minecraft:leatherworker" : "minecraft:butcher";
                }
                return (professionId == 5) ? "minecraft:nitwit" : "minecraft:none";
            }
        }
    }
    
    public static void register() {
        final DataConverter<MapType, MapType> converter = new DataConverter<MapType, MapType>(1918) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final int profession = data.getInt("Profession");
                final int career = data.getInt("Career");
                final int careerLevel = data.getInt("CareerLevel", 1);
                data.remove("Profession");
                data.remove("Career");
                data.remove("CareerLevel");
                final MapType villagerData = Types.NBT.createEmptyMap();
                data.setMap("VillagerData", villagerData);
                villagerData.setString("type", "minecraft:plains");
                villagerData.setString("profession", V1918.getProfessionString(profession, career));
                villagerData.setInt("level", careerLevel);
                return null;
            }
        };
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:villager", converter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:zombie_villager", converter);
    }
    
    private V1918() {
    }
}
