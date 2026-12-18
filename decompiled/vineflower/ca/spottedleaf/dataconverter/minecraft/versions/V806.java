package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.Types;

public final class V806 {
   private static final int VERSION = 806;

   public static void register() {
      DataConverter<MapType, MapType> potionWaterUpdater = new DataConverter<MapType, MapType>(806) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            MapType tag = data.getMap("tag");
            if (tag == null) {
               tag = Types.NBT.createEmptyMap();
               data.setMap("tag", tag);
            }

            if (!tag.hasKey("Potion", ObjectType.STRING)) {
               tag.setString("Potion", "minecraft:water");
            }

            return null;
         }
      };
      MCTypeRegistry.ITEM_STACK.addConverterForId("minecraft:potion", potionWaterUpdater);
      MCTypeRegistry.ITEM_STACK.addConverterForId("minecraft:splash_potion", potionWaterUpdater);
      MCTypeRegistry.ITEM_STACK.addConverterForId("minecraft:lingering_potion", potionWaterUpdater);
      MCTypeRegistry.ITEM_STACK.addConverterForId("minecraft:tipped_arrow", potionWaterUpdater);
   }

   private V806() {
   }
}
