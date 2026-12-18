package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.Types;

public final class V110 {
   private static final int VERSION = 110;

   public static void register() {
      MCTypeRegistry.ENTITY.addConverterForId("EntityHorse", new DataConverter<MapType, MapType>(110) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            if (data.getBoolean("Saddle") && !data.hasKey("SaddleItem", ObjectType.MAP)) {
               MapType saddleItem = Types.NBT.createEmptyMap();
               data.remove("Saddle");
               data.setMap("SaddleItem", saddleItem);
               saddleItem.setString("id", "minecraft:saddle");
               saddleItem.setByte("Count", (byte)1);
               saddleItem.setShort("Damage", (short)0);
               return null;
            } else {
               return null;
            }
         }
      });
   }

   private V110() {
   }
}
