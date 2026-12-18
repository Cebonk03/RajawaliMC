package ca.spottedleaf.dataconverter.minecraft.converters.stats;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.HelperBlockFlatteningV1450;
import ca.spottedleaf.dataconverter.minecraft.converters.itemstack.ConverterFlattenItemStack;
import ca.spottedleaf.dataconverter.minecraft.versions.V1451;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.Types;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;

public final class ConverterFlattenStats {
   private static final int VERSION = 1451;
   private static final int VERSION_STEP = 6;
   private static final Set<String> SPECIAL_OBJECTIVE_CRITERIA = new HashSet<>(
      Set.of(
         "dummy",
         "trigger",
         "deathCount",
         "playerKillCount",
         "totalKillCount",
         "health",
         "food",
         "air",
         "armor",
         "xp",
         "level",
         "killedByTeam.aqua",
         "killedByTeam.black",
         "killedByTeam.blue",
         "killedByTeam.dark_aqua",
         "killedByTeam.dark_blue",
         "killedByTeam.dark_gray",
         "killedByTeam.dark_green",
         "killedByTeam.dark_purple",
         "killedByTeam.dark_red",
         "killedByTeam.gold",
         "killedByTeam.gray",
         "killedByTeam.green",
         "killedByTeam.light_purple",
         "killedByTeam.red",
         "killedByTeam.white",
         "killedByTeam.yellow",
         "teamkill.aqua",
         "teamkill.black",
         "teamkill.blue",
         "teamkill.dark_aqua",
         "teamkill.dark_blue",
         "teamkill.dark_gray",
         "teamkill.dark_green",
         "teamkill.dark_purple",
         "teamkill.dark_red",
         "teamkill.gold",
         "teamkill.gray",
         "teamkill.green",
         "teamkill.light_purple",
         "teamkill.red",
         "teamkill.white",
         "teamkill.yellow"
      )
   );
   private static final Set<String> SKIP = new HashSet<>(
      ImmutableSet.builder()
         .add("stat.craftItem.minecraft.spawn_egg")
         .add("stat.useItem.minecraft.spawn_egg")
         .add("stat.breakItem.minecraft.spawn_egg")
         .add("stat.pickup.minecraft.spawn_egg")
         .add("stat.drop.minecraft.spawn_egg")
         .build()
   );
   private static final Map<String, String> CUSTOM_MAP = new HashMap<>(
      ImmutableMap.builder()
         .put("stat.leaveGame", "minecraft:leave_game")
         .put("stat.playOneMinute", "minecraft:play_one_minute")
         .put("stat.timeSinceDeath", "minecraft:time_since_death")
         .put("stat.sneakTime", "minecraft:sneak_time")
         .put("stat.walkOneCm", "minecraft:walk_one_cm")
         .put("stat.crouchOneCm", "minecraft:crouch_one_cm")
         .put("stat.sprintOneCm", "minecraft:sprint_one_cm")
         .put("stat.swimOneCm", "minecraft:swim_one_cm")
         .put("stat.fallOneCm", "minecraft:fall_one_cm")
         .put("stat.climbOneCm", "minecraft:climb_one_cm")
         .put("stat.flyOneCm", "minecraft:fly_one_cm")
         .put("stat.diveOneCm", "minecraft:dive_one_cm")
         .put("stat.minecartOneCm", "minecraft:minecart_one_cm")
         .put("stat.boatOneCm", "minecraft:boat_one_cm")
         .put("stat.pigOneCm", "minecraft:pig_one_cm")
         .put("stat.horseOneCm", "minecraft:horse_one_cm")
         .put("stat.aviateOneCm", "minecraft:aviate_one_cm")
         .put("stat.jump", "minecraft:jump")
         .put("stat.drop", "minecraft:drop")
         .put("stat.damageDealt", "minecraft:damage_dealt")
         .put("stat.damageTaken", "minecraft:damage_taken")
         .put("stat.deaths", "minecraft:deaths")
         .put("stat.mobKills", "minecraft:mob_kills")
         .put("stat.animalsBred", "minecraft:animals_bred")
         .put("stat.playerKills", "minecraft:player_kills")
         .put("stat.fishCaught", "minecraft:fish_caught")
         .put("stat.talkedToVillager", "minecraft:talked_to_villager")
         .put("stat.tradedWithVillager", "minecraft:traded_with_villager")
         .put("stat.cakeSlicesEaten", "minecraft:eat_cake_slice")
         .put("stat.cauldronFilled", "minecraft:fill_cauldron")
         .put("stat.cauldronUsed", "minecraft:use_cauldron")
         .put("stat.armorCleaned", "minecraft:clean_armor")
         .put("stat.bannerCleaned", "minecraft:clean_banner")
         .put("stat.brewingstandInteraction", "minecraft:interact_with_brewingstand")
         .put("stat.beaconInteraction", "minecraft:interact_with_beacon")
         .put("stat.dropperInspected", "minecraft:inspect_dropper")
         .put("stat.hopperInspected", "minecraft:inspect_hopper")
         .put("stat.dispenserInspected", "minecraft:inspect_dispenser")
         .put("stat.noteblockPlayed", "minecraft:play_noteblock")
         .put("stat.noteblockTuned", "minecraft:tune_noteblock")
         .put("stat.flowerPotted", "minecraft:pot_flower")
         .put("stat.trappedChestTriggered", "minecraft:trigger_trapped_chest")
         .put("stat.enderchestOpened", "minecraft:open_enderchest")
         .put("stat.itemEnchanted", "minecraft:enchant_item")
         .put("stat.recordPlayed", "minecraft:play_record")
         .put("stat.furnaceInteraction", "minecraft:interact_with_furnace")
         .put("stat.craftingTableInteraction", "minecraft:interact_with_crafting_table")
         .put("stat.chestOpened", "minecraft:open_chest")
         .put("stat.sleepInBed", "minecraft:sleep_in_bed")
         .put("stat.shulkerBoxOpened", "minecraft:open_shulker_box")
         .build()
   );
   private static final String BLOCK_KEY = "stat.mineBlock";
   private static final String NEW_BLOCK_KEY = "minecraft:mined";
   private static final Map<String, String> ITEM_KEYS = new HashMap<>(
      ImmutableMap.builder()
         .put("stat.craftItem", "minecraft:crafted")
         .put("stat.useItem", "minecraft:used")
         .put("stat.breakItem", "minecraft:broken")
         .put("stat.pickup", "minecraft:picked_up")
         .put("stat.drop", "minecraft:dropped")
         .build()
   );
   private static final Map<String, String> ENTITY_KEYS = new HashMap<>(
      ImmutableMap.builder().put("stat.entityKilledBy", "minecraft:killed_by").put("stat.killEntity", "minecraft:killed").build()
   );
   private static final Map<String, String> ENTITIES = new HashMap<>(
      ImmutableMap.builder()
         .put("Bat", "minecraft:bat")
         .put("Blaze", "minecraft:blaze")
         .put("CaveSpider", "minecraft:cave_spider")
         .put("Chicken", "minecraft:chicken")
         .put("Cow", "minecraft:cow")
         .put("Creeper", "minecraft:creeper")
         .put("Donkey", "minecraft:donkey")
         .put("ElderGuardian", "minecraft:elder_guardian")
         .put("Enderman", "minecraft:enderman")
         .put("Endermite", "minecraft:endermite")
         .put("EvocationIllager", "minecraft:evocation_illager")
         .put("Ghast", "minecraft:ghast")
         .put("Guardian", "minecraft:guardian")
         .put("Horse", "minecraft:horse")
         .put("Husk", "minecraft:husk")
         .put("Llama", "minecraft:llama")
         .put("LavaSlime", "minecraft:magma_cube")
         .put("MushroomCow", "minecraft:mooshroom")
         .put("Mule", "minecraft:mule")
         .put("Ozelot", "minecraft:ocelot")
         .put("Parrot", "minecraft:parrot")
         .put("Pig", "minecraft:pig")
         .put("PolarBear", "minecraft:polar_bear")
         .put("Rabbit", "minecraft:rabbit")
         .put("Sheep", "minecraft:sheep")
         .put("Shulker", "minecraft:shulker")
         .put("Silverfish", "minecraft:silverfish")
         .put("SkeletonHorse", "minecraft:skeleton_horse")
         .put("Skeleton", "minecraft:skeleton")
         .put("Slime", "minecraft:slime")
         .put("Spider", "minecraft:spider")
         .put("Squid", "minecraft:squid")
         .put("Stray", "minecraft:stray")
         .put("Vex", "minecraft:vex")
         .put("Villager", "minecraft:villager")
         .put("VindicationIllager", "minecraft:vindication_illager")
         .put("Witch", "minecraft:witch")
         .put("WitherSkeleton", "minecraft:wither_skeleton")
         .put("Wolf", "minecraft:wolf")
         .put("ZombieHorse", "minecraft:zombie_horse")
         .put("PigZombie", "minecraft:zombie_pigman")
         .put("ZombieVillager", "minecraft:zombie_villager")
         .put("Zombie", "minecraft:zombie")
         .build()
   );
   private static final String NEW_CUSTOM_KEY = "minecraft:custom";

   private ConverterFlattenStats() {
   }

   private static String upgradeItem(String itemName) {
      return ConverterFlattenItemStack.flattenItem(itemName, 0);
   }

   private static String upgradeBlock(String block) {
      return HelperBlockFlatteningV1450.getNewBlockName(block);
   }

   private static ConverterFlattenStats.StatType convertLegacyKey(String key) {
      if (SKIP.contains(key)) {
         return null;
      } else {
         String custom = CUSTOM_MAP.get(key);
         if (custom != null) {
            return new ConverterFlattenStats.StatType("minecraft:custom", custom);
         } else {
            int i = StringUtils.ordinalIndexOf(key, ".", 2);
            if (i < 0) {
               return null;
            } else {
               String stat = key.substring(0, i);
               if ("stat.mineBlock".equals(stat)) {
                  return new ConverterFlattenStats.StatType("minecraft:mined", upgradeBlock(key.substring(i + 1).replace('.', ':')));
               } else {
                  String itemStat = ITEM_KEYS.get(stat);
                  if (itemStat != null) {
                     String itemId = key.substring(i + 1).replace('.', ':');
                     String flattenedItem = upgradeItem(itemId);
                     return new ConverterFlattenStats.StatType(itemStat, flattenedItem == null ? itemId : flattenedItem);
                  } else {
                     String entityStat = ENTITY_KEYS.get(stat);
                     if (entityStat != null) {
                        String entityId = key.substring(i + 1).replace('.', ':');
                        return new ConverterFlattenStats.StatType(entityStat, ENTITIES.getOrDefault(entityId, entityId));
                     } else {
                        return null;
                     }
                  }
               }
            }
         }
      }
   }

   public static DataConverter<MapType, MapType> makeStatsConverter() {
      return new DataConverter<MapType, MapType>(1451, 6) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            MapType stats = Types.NBT.createEmptyMap();

            for (String statKey : data.keys()) {
               Number value = data.getNumber(statKey);
               if (value != null) {
                  ConverterFlattenStats.StatType converted = ConverterFlattenStats.convertLegacyKey(statKey);
                  if (converted != null) {
                     stats.getOrCreateMap(converted.category()).setGeneric(converted.key(), value);
                  }
               }
            }

            data.clear();
            data.setMap("stats", stats);
            return null;
         }
      };
   }

   public static DataConverter<MapType, MapType> makeObjectiveConverter() {
      return new DataConverter<MapType, MapType>(1451, 6) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            this.convertCriteriaName(data, "CriteriaName");
            MapType criteriaType = data.getMap("CriteriaType");
            if (criteriaType != null && "_special".equals(criteriaType.getString("type"))) {
               this.convertCriteriaName(criteriaType, "id");
            }

            return null;
         }

         private void convertCriteriaName(MapType data, String key) {
            String criteriaName = data.getString(key);
            if (criteriaName != null) {
               if (!ConverterFlattenStats.SPECIAL_OBJECTIVE_CRITERIA.contains(criteriaName)) {
                  ConverterFlattenStats.StatType converted = ConverterFlattenStats.convertLegacyKey(criteriaName);
                  data.setString(key, converted == null ? "dummy" : V1451.packWithDot(converted.category()) + ":" + V1451.packWithDot(converted.key()));
               }
            }
         }
      };
   }

   private record StatType(String category, String key) {
   }
}
