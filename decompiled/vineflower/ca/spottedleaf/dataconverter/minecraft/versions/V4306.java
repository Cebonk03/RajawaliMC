package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4306 {
   private static final int VERSION = 4306;

   public static void register() {
      MCTypeRegistry.ENTITY.addConverterForId("minecraft:potion", new DataConverter<MapType, MapType>(4306) {
         private static boolean matchItem(MapType item, String id) {
            return item == null ? false : id.equals(item.getString("id"));
         }

         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            data.setString("id", matchItem(data.getMap("Item"), "minecraft:lingering_potion") ? "minecraft:lingering_potion" : "minecraft:splash_potion");
            return null;
         }
      });
      MCTypeRegistry.ENTITY.copyWalkers(4306, "minecraft:potion", "minecraft:splash_potion");
      MCTypeRegistry.ENTITY.copyWalkers(4306, "minecraft:potion", "minecraft:lingering_potion");
      MCTypeRegistry.ENTITY.addWalker(4306, "minecraft:potion", DataWalker.noOp());
   }

   private V4306() {
   }
}
