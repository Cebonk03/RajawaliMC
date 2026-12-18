package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterAbstractEntityRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V1928 {
   private static final int VERSION = 1928;

   public static void register() {
      ConverterAbstractEntityRename.register(1928, new HashMap<>(ImmutableMap.of("minecraft:illager_beast", "minecraft:ravager"))::get);
      ConverterAbstractItemRename.register(1928, new HashMap<>(ImmutableMap.of("minecraft:illager_beast_spawn_egg", "minecraft:ravager_spawn_egg"))::get);
   }

   private V1928() {
   }
}
