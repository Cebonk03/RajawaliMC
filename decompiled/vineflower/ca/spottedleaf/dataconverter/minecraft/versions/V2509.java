package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterAbstractEntityRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V2509 {
   private static final int VERSION = 2509;

   public static void register() {
      ConverterAbstractItemRename.register(
         2509, new HashMap<>(ImmutableMap.of("minecraft:zombie_pigman_spawn_egg", "minecraft:zombified_piglin_spawn_egg"))::get
      );
      ConverterAbstractEntityRename.register(2509, new HashMap<>(ImmutableMap.of("minecraft:zombie_pigman", "minecraft:zombified_piglin"))::get);
   }

   private V2509() {
   }
}
