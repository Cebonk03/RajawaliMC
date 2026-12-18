package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.HelperSpawnEggNameV105;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.Types;

public final class V105 {
   private static final int VERSION = 105;

   public static void register() {
      MCTypeRegistry.ITEM_STACK.addConverterForId("minecraft:spawn_egg", new DataConverter<MapType, MapType>(105) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            MapType tag = data.getMap("tag");
            if (tag == null) {
               tag = Types.NBT.createEmptyMap();
            }

            short damage = data.getShort("Damage");
            if (damage != 0) {
               data.setShort("Damage", (short)0);
            }

            MapType entityTag = tag.getMap("EntityTag");
            if (entityTag == null) {
               entityTag = Types.NBT.createEmptyMap();
            }

            if (!entityTag.hasKey("id", ObjectType.STRING)) {
               String converted = HelperSpawnEggNameV105.getSpawnNameFromId(damage);
               if (converted != null) {
                  entityTag.setString("id", converted);
                  tag.setMap("EntityTag", entityTag);
                  data.setMap("tag", tag);
               }
            }

            return null;
         }
      });
   }

   private V105() {
   }
}
