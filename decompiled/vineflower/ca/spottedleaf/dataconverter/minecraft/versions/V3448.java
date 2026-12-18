package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerListPaths;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3448 {
   private static final int VERSION = 3448;

   public static void register() {
      MCTypeRegistry.TILE_ENTITY.addWalker(3448, "minecraft:decorated_pot", new DataWalkerListPaths<>(MCTypeRegistry.ITEM_NAME, "sherds"));
      MCTypeRegistry.TILE_ENTITY.addWalker(3448, "minecraft:decorated_pot", new DataWalkerItems("item"));
      MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:decorated_pot", new DataConverter<MapType, MapType>(3448) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            RenameHelper.renameSingle(data, "shards", "sherds");
            return null;
         }
      });
   }

   private V3448() {
   }
}
