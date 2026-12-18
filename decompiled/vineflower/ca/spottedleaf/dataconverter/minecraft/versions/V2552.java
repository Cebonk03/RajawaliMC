package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.helpers.ConverterAbstractStringValueTypeRename;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V2552 {
   private static final int VERSION = 2552;

   public static void register() {
      ConverterAbstractStringValueTypeRename.register(
         2552, MCTypeRegistry.BIOME, new HashMap<>(ImmutableMap.of("minecraft:nether", "minecraft:nether_wastes"))::get
      );
   }

   private V2552() {
   }
}
