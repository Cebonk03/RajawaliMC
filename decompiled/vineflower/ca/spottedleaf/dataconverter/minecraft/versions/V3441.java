package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.chunk.ConverterAddBlendingData;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3441 {
   private static final int VERSION = 3441;

   public static void register() {
      MCTypeRegistry.CHUNK.addStructureConverter(new ConverterAddBlendingData(3441));
   }

   private V3441() {
   }
}
