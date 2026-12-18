package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterAbstractEntityRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V1483 {
   private static final int VERSION = 1483;

   public static void register() {
      ConverterAbstractEntityRename.register(1483, new HashMap<>(ImmutableMap.of("minecraft:puffer_fish", "minecraft:pufferfish"))::get);
      ConverterAbstractItemRename.register(1483, new HashMap<>(ImmutableMap.of("minecraft:puffer_fish_spawn_egg", "minecraft:pufferfish_spawn_egg"))::get);
      MCTypeRegistry.ENTITY.copyWalkers(1483, "minecraft:puffer_fish", "minecraft:pufferfish");
   }

   private V1483() {
   }
}
