package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import java.util.concurrent.ThreadLocalRandom;

public final class V502 {
   private static final int VERSION = 502;

   public static void register() {
      ConverterAbstractItemRename.register(502, name -> "minecraft:cooked_fished".equals(name) ? "minecraft:cooked_fish" : null);
      MCTypeRegistry.ENTITY.addConverterForId("Zombie", new DataConverter<MapType, MapType>(502) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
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
