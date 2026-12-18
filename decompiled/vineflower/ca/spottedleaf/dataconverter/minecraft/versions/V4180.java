package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.leveldat.ConverterRemoveFeatureFlag;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.Arrays;
import java.util.HashSet;

public final class V4180 {
   private static final int VERSION = 4180;

   public static void register() {
      MCTypeRegistry.LIGHTWEIGHT_LEVEL.addStructureConverter(new ConverterRemoveFeatureFlag(4180, new HashSet<>(Arrays.asList("minecraft:winter_drop"))));
   }

   private V4180() {
   }
}
