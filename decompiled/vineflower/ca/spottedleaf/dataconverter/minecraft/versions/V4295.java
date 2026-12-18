package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.chunk.ConverterAddBlendingData;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4295 {
   private static final int VERSION = 4295;

   public static void register() {
      MCTypeRegistry.CHUNK.addStructureConverter(new ConverterAddBlendingData(4295));
   }

   private V4295() {
   }
}
