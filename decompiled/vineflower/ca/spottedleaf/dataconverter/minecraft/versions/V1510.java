package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterAbstractEntityRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.converters.recipe.ConverterAbstractRecipeRename;
import ca.spottedleaf.dataconverter.minecraft.converters.stats.ConverterAbstractStatsRename;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import java.util.Map;

public final class V1510 {
   public static final Map<String, String> RENAMED_ENTITY_IDS = new HashMap<>(
      ImmutableMap.builder()
         .put("minecraft:commandblock_minecart", "minecraft:command_block_minecart")
         .put("minecraft:ender_crystal", "minecraft:end_crystal")
         .put("minecraft:snowman", "minecraft:snow_golem")
         .put("minecraft:evocation_illager", "minecraft:evoker")
         .put("minecraft:evocation_fangs", "minecraft:evoker_fangs")
         .put("minecraft:illusion_illager", "minecraft:illusioner")
         .put("minecraft:vindication_illager", "minecraft:vindicator")
         .put("minecraft:villager_golem", "minecraft:iron_golem")
         .put("minecraft:xp_orb", "minecraft:experience_orb")
         .put("minecraft:xp_bottle", "minecraft:experience_bottle")
         .put("minecraft:eye_of_ender_signal", "minecraft:eye_of_ender")
         .put("minecraft:fireworks_rocket", "minecraft:firework_rocket")
         .build()
   );
   public static final Map<String, String> RENAMED_BLOCKS = new HashMap<>(
      ImmutableMap.builder()
         .put("minecraft:portal", "minecraft:nether_portal")
         .put("minecraft:oak_bark", "minecraft:oak_wood")
         .put("minecraft:spruce_bark", "minecraft:spruce_wood")
         .put("minecraft:birch_bark", "minecraft:birch_wood")
         .put("minecraft:jungle_bark", "minecraft:jungle_wood")
         .put("minecraft:acacia_bark", "minecraft:acacia_wood")
         .put("minecraft:dark_oak_bark", "minecraft:dark_oak_wood")
         .put("minecraft:stripped_oak_bark", "minecraft:stripped_oak_wood")
         .put("minecraft:stripped_spruce_bark", "minecraft:stripped_spruce_wood")
         .put("minecraft:stripped_birch_bark", "minecraft:stripped_birch_wood")
         .put("minecraft:stripped_jungle_bark", "minecraft:stripped_jungle_wood")
         .put("minecraft:stripped_acacia_bark", "minecraft:stripped_acacia_wood")
         .put("minecraft:stripped_dark_oak_bark", "minecraft:stripped_dark_oak_wood")
         .put("minecraft:mob_spawner", "minecraft:spawner")
         .build()
   );
   public static final Map<String, String> RENAMED_ITEMS = new HashMap<>(
      ImmutableMap.builder()
         .putAll(RENAMED_BLOCKS)
         .put("minecraft:clownfish", "minecraft:tropical_fish")
         .put("minecraft:chorus_fruit_popped", "minecraft:popped_chorus_fruit")
         .put("minecraft:evocation_illager_spawn_egg", "minecraft:evoker_spawn_egg")
         .put("minecraft:vindication_illager_spawn_egg", "minecraft:vindicator_spawn_egg")
         .build()
   );
   private static final Map<String, String> RECIPES_UPDATES = new HashMap<>(
      ImmutableMap.builder()
         .put("minecraft:acacia_bark", "minecraft:acacia_wood")
         .put("minecraft:birch_bark", "minecraft:birch_wood")
         .put("minecraft:dark_oak_bark", "minecraft:dark_oak_wood")
         .put("minecraft:jungle_bark", "minecraft:jungle_wood")
         .put("minecraft:oak_bark", "minecraft:oak_wood")
         .put("minecraft:spruce_bark", "minecraft:spruce_wood")
         .build()
   );
   private static final int VERSION = 1510;

   public static void register() {
      ConverterAbstractBlockRename.register(1510, RENAMED_BLOCKS::get);
      ConverterAbstractItemRename.register(1510, RENAMED_ITEMS::get);
      ConverterAbstractRecipeRename.register(1510, RECIPES_UPDATES::get);
      ConverterAbstractEntityRename.register(1510, input -> {
         if (input.startsWith("minecraft:bred_")) {
            input = "minecraft:".concat(input.substring("minecraft:bred_".length()));
         }

         return RENAMED_ENTITY_IDS.get(input);
      });
      ConverterAbstractStatsRename.register(
         1510,
         new HashMap<>(ImmutableMap.of("minecraft:swim_one_cm", "minecraft:walk_on_water_one_cm", "minecraft:dive_one_cm", "minecraft:walk_under_water_one_cm"))::get
      );
      MCTypeRegistry.ENTITY.copyWalkers(1510, "minecraft:commandblock_minecart", "minecraft:command_block_minecart");
      MCTypeRegistry.ENTITY.copyWalkers(1510, "minecraft:ender_crystal", "minecraft:end_crystal");
      MCTypeRegistry.ENTITY.copyWalkers(1510, "minecraft:snowman", "minecraft:snow_golem");
      MCTypeRegistry.ENTITY.copyWalkers(1510, "minecraft:evocation_illager", "minecraft:evoker");
      MCTypeRegistry.ENTITY.copyWalkers(1510, "minecraft:evocation_fangs", "minecraft:evoker_fangs");
      MCTypeRegistry.ENTITY.copyWalkers(1510, "minecraft:illusion_illager", "minecraft:illusioner");
      MCTypeRegistry.ENTITY.copyWalkers(1510, "minecraft:vindication_illager", "minecraft:vindicator");
      MCTypeRegistry.ENTITY.copyWalkers(1510, "minecraft:villager_golem", "minecraft:iron_golem");
      MCTypeRegistry.ENTITY.copyWalkers(1510, "minecraft:xp_orb", "minecraft:experience_orb");
      MCTypeRegistry.ENTITY.copyWalkers(1510, "minecraft:xp_bottle", "minecraft:experience_bottle");
      MCTypeRegistry.ENTITY.copyWalkers(1510, "minecraft:eye_of_ender_signal", "minecraft:eye_of_ender");
      MCTypeRegistry.ENTITY.copyWalkers(1510, "minecraft:fireworks_rocket", "minecraft:firework_rocket");
   }

   private V1510() {
   }
}
