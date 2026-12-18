package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.Types;

public final class V1946 {
   private static final int VERSION = 1946;

   public static void register() {
      MCTypeRegistry.POI_CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(1946) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            MapType sections = Types.NBT.createEmptyMap();
            data.setMap("Sections", sections);

            for (int y = 0; y < 16; y++) {
               String key = Integer.toString(y);
               Object records = data.getGeneric(key);
               if (records != null) {
                  data.remove(key);
                  MapType section = Types.NBT.createEmptyMap();
                  section.setGeneric("Records", records);
                  sections.setMap(key, section);
               }
            }

            return null;
         }
      });
   }

   private V1946() {
   }
}
