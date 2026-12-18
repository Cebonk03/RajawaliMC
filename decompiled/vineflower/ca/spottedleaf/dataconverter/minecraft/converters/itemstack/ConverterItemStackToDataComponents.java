package ca.spottedleaf.dataconverter.minecraft.converters.itemstack;

import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.minecraft.util.ComponentUtils;
import ca.spottedleaf.dataconverter.minecraft.versions.V3818;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.TypeUtil;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.util.Mth;

public final class ConverterItemStackToDataComponents {
   private static final int TOOLTIP_FLAG_HIDE_ENCHANTMENTS = 1;
   private static final int TOOLTIP_FLAG_HIDE_MODIFIERS = 2;
   private static final int TOOLTIP_FLAG_HIDE_UNBREAKABLE = 4;
   private static final int TOOLTIP_FLAG_HIDE_CAN_DESTROY = 8;
   private static final int TOOLTIP_FLAG_HIDE_CAN_PLACE = 16;
   private static final int TOOLTIP_FLAG_HIDE_ADDITIONAL = 32;
   private static final int TOOLTIP_FLAG_HIDE_DYE = 64;
   private static final int TOOLTIP_FLAG_HIDE_UPGRADES = 128;
   private static final int DEFAULT_LEATHER_COLOUR = 10511680;
   private static final String[] BUCKETED_MOB_TAGS = new String[]{
      "NoAI", "Silent", "NoGravity", "Glowing", "Invulnerable", "Health", "Age", "Variant", "HuntingCooldown", "BucketVariantTag"
   };
   private static final Set<String> BOOLEAN_BLOCK_STATE_PROPERTIES = new HashSet<>(
      Arrays.asList(
         "attached",
         "bottom",
         "conditional",
         "disarmed",
         "drag",
         "enabled",
         "extended",
         "eye",
         "falling",
         "hanging",
         "has_bottle_0",
         "has_bottle_1",
         "has_bottle_2",
         "has_record",
         "has_book",
         "inverted",
         "in_wall",
         "lit",
         "locked",
         "occupied",
         "open",
         "persistent",
         "powered",
         "short",
         "signal_fire",
         "snowy",
         "triggered",
         "unstable",
         "waterlogged",
         "berries",
         "bloom",
         "shrieking",
         "can_summon",
         "up",
         "down",
         "north",
         "east",
         "south",
         "west",
         "slot_0_occupied",
         "slot_1_occupied",
         "slot_2_occupied",
         "slot_3_occupied",
         "slot_4_occupied",
         "slot_5_occupied",
         "cracked",
         "crafting"
      )
   );
   private static final String[] MAP_DECORATION_CONVERSION_TABLE = new String[34];

   private static String convertMapDecorationId(int type) {
      return type >= 0 && type < MAP_DECORATION_CONVERSION_TABLE.length ? MAP_DECORATION_CONVERSION_TABLE[type] : MAP_DECORATION_CONVERSION_TABLE[0];
   }

   private static void convertBlockStateProperties(MapType properties) {
      for (String key : properties.keys()) {
         if (properties.getGeneric(key) instanceof Number number) {
            if (BOOLEAN_BLOCK_STATE_PROPERTIES.contains(key)) {
               properties.setString(key, Boolean.toString(number.byteValue() != 0));
            } else {
               properties.setString(key, number.toString());
            }
         }
      }
   }

   private static void convertTileEntity(MapType tileEntity, ConverterItemStackToDataComponents.TransientItemStack transientItem) {
      Object lock = tileEntity.getGeneric("Lock");
      if (lock != null) {
         tileEntity.remove("Lock");
         transientItem.componentSetGeneric("minecraft:lock", lock);
      }

      Object lootTable = tileEntity.getGeneric("LootTable");
      if (lootTable != null) {
         MapType containerLoot = tileEntity.getTypeUtil().createEmptyMap();
         transientItem.componentSetMap("minecraft:container_loot", containerLoot);
         containerLoot.setGeneric("loot_table", lootTable);
         long seed = tileEntity.getLong("LootTableSeed", 0L);
         if (seed != 0L) {
            containerLoot.setLong("seed", seed);
         }

         tileEntity.remove("LootTable");
         tileEntity.remove("LootTableSeed");
      }

      String id = NamespaceUtil.correctNamespace(tileEntity.getString("id", ""));
      switch (id) {
         case "minecraft:skull":
            Object noteBlockSound = tileEntity.getGeneric("note_block_sound");
            if (noteBlockSound != null) {
               tileEntity.remove("note_block_sound");
               transientItem.componentSetGeneric("minecraft:note_block_sound", noteBlockSound);
            }
            break;
         case "minecraft:decorated_pot":
            Object sherds = tileEntity.getGeneric("sherds");
            if (sherds != null) {
               tileEntity.remove("sherds");
               transientItem.componentSetGeneric("minecraft:pot_decorations", sherds);
            }

            Object item = tileEntity.getGeneric("item");
            if (item != null) {
               tileEntity.remove("item");
               ListType container = tileEntity.getTypeUtil().createEmptyList();
               transientItem.componentSetList("minecraft:container", container);
               MapType wrappedItem = tileEntity.getTypeUtil().createEmptyMap();
               container.addMap(wrappedItem);
               wrappedItem.setInt("slot", 0);
               wrappedItem.setGeneric("item", item);
            }
            break;
         case "minecraft:banner":
            Object patterns = tileEntity.getGeneric("patterns");
            if (patterns != null) {
               tileEntity.remove("patterns");
               transientItem.componentSetGeneric("minecraft:banner_patterns", patterns);
            }

            Number base = tileEntity.getNumber("Base");
            if (base != null) {
               tileEntity.remove("Base");
               transientItem.componentSetString("minecraft:base_color", V3818.getBannerColour(base.intValue()));
            }
            break;
         case "minecraft:shulker_box":
         case "minecraft:chest":
         case "minecraft:trapped_chest":
         case "minecraft:furnace":
         case "minecraft:ender_chest":
         case "minecraft:dispenser":
         case "minecraft:dropper":
         case "minecraft:brewing_stand":
         case "minecraft:hopper":
         case "minecraft:barrel":
         case "minecraft:smoker":
         case "minecraft:blast_furnace":
         case "minecraft:campfire":
         case "minecraft:chiseled_bookshelf":
         case "minecraft:crafter":
            ListType items = tileEntity.getList("Items", ObjectType.MAP);
            tileEntity.remove("Items");
            if (items != null && items.size() > 0) {
               transientItem.componentSetList("minecraft:container", items);
               int i = 0;

               for (int len = items.size(); i < len; i++) {
                  MapType item = items.getMap(i);
                  int slot = item.getByte("Slot", (byte)0) & 255;
                  item.remove("Slot");
                  MapType wrappedItem = item.getTypeUtil().createEmptyMap();
                  items.setMap(i, wrappedItem);
                  wrappedItem.setInt("slot", slot);
                  wrappedItem.setMap("item", item);
               }
            }
            break;
         case "minecraft:beehive":
            Object bees = tileEntity.getGeneric("bees");
            if (bees != null) {
               tileEntity.remove("bees");
               transientItem.componentSetGeneric("minecraft:bees", bees);
            }
      }
   }

   private static void convertEnchantments(
      ConverterItemStackToDataComponents.TransientItemStack transientItem, TypeUtil<?> type, String tagKey, String componentKey, boolean hideToolTip
   ) {
      ListType enchantments = transientItem.tagRemoveList(tagKey, ObjectType.MAP);
      if (enchantments != null && enchantments.size() != 0) {
         MapType newEnchantments = type.createEmptyMap();
         int i = 0;

         for (int len = enchantments.size(); i < len; i++) {
            MapType enchantment = enchantments.getMap(i);
            String id = enchantment.getString("id");
            Number level = enchantment.getNumber("lvl");
            if (id != null && level != null) {
               int clampedLvl = Mth.clamp(level.intValue(), 0, 255);
               if (clampedLvl > 0) {
                  newEnchantments.setInt(id, clampedLvl);
               }
            }
         }

         if (!newEnchantments.isEmpty() || hideToolTip) {
            MapType newEnchants = type.createEmptyMap();
            transientItem.componentSetMap(componentKey, newEnchants);
            newEnchants.setMap("levels", newEnchantments);
            if (hideToolTip) {
               newEnchants.setBoolean("show_in_tooltip", false);
            }
         }
      } else if (hideToolTip) {
         MapType newEnchants = type.createEmptyMap();
         transientItem.componentSetMap(componentKey, newEnchants);
         newEnchants.setMap("levels", type.createEmptyMap());
         newEnchants.setBoolean("show_in_tooltip", false);
      }

      if (enchantments != null && enchantments.size() == 0) {
         transientItem.componentSetBoolean("minecraft:enchantment_glint_override", true);
      }
   }

   private static void convertDisplay(ConverterItemStackToDataComponents.TransientItemStack transientItem, TypeUtil<?> type, int flags) {
      MapType display = transientItem.tag.getMap("display");
      if (display != null) {
         String name = display.getString("Name");
         display.remove("Name");
         if (name != null && ComponentUtils.isValidJson(name)) {
            transientItem.componentSetGeneric("minecraft:custom_name", name);
         }

         ListType lore = display.getList("Lore", ObjectType.STRING);
         display.remove("Lore");
         if (lore != null) {
            ListType validLore = type.createEmptyList();
            int i = 0;

            for (int len = lore.size(); i < len; i++) {
               String loreEntry = lore.getString(i);
               if (ComponentUtils.isValidJson(loreEntry)) {
                  validLore.addString(loreEntry);
               }
            }

            transientItem.componentSetGeneric("minecraft:lore", validLore);
         }
      }

      Number color = display == null ? null : display.getNumber("color");
      boolean hideDye = (flags & 64) != 0;
      if (hideDye || color != null) {
         if (color != null) {
            display.remove("color");
         }

         MapType dyedColor = type.createEmptyMap();
         transientItem.componentSetMap("minecraft:dyed_color", dyedColor);
         dyedColor.setInt("rgb", color == null ? 10511680 : color.intValue());
         if (hideDye) {
            dyedColor.setBoolean("show_in_tooltip", false);
         }
      }

      Object locName = display == null ? null : display.getGeneric("LocName");
      if (locName != null) {
         display.remove("LocName");
         if (locName instanceof String locNameString) {
            transientItem.componentSetString("minecraft:item_name", ComponentUtils.createTranslatableComponent(locNameString));
         }
      }

      if (display != null && "minecraft:filled_map".equals(transientItem.id)) {
         Object mapColor = display.getGeneric("MapColor");
         if (mapColor != null) {
            display.remove("MapColor");
            transientItem.componentSetGeneric("minecraft:map_color", mapColor);
         }
      }

      if (display != null && display.isEmpty()) {
         transientItem.tagRemoveMap("display");
      }
   }

   public static MapType convertBlockStatePredicate(String value, TypeUtil<?> type) {
      int propertyStart = value.indexOf(91);
      int nbtStart = value.indexOf(123);
      int blockNameEnd = value.length();
      if (propertyStart != -1) {
         blockNameEnd = propertyStart;
      }

      if (nbtStart != -1) {
         blockNameEnd = Math.min(blockNameEnd, nbtStart);
      }

      MapType ret = type.createEmptyMap();
      String blockName = value.substring(0, blockNameEnd);
      ret.setString("blocks", blockName.trim());
      if (propertyStart != -1) {
         int propertyEnd = value.indexOf(93, propertyStart + 1);
         if (propertyEnd != -1) {
            MapType state = type.createEmptyMap();
            ret.setMap("state", state);

            for (String property : value.substring(propertyStart + 1, propertyEnd).split(",")) {
               int separatorIdx = property.indexOf(61);
               if (separatorIdx != -1) {
                  String propertyKey = property.substring(0, separatorIdx).trim();
                  String propertyValue = property.substring(separatorIdx + 1);
                  state.setString(propertyKey, propertyValue);
               }
            }
         }
      }

      if (nbtStart != -1) {
         int nbtEnd = value.indexOf(125, nbtStart + 1);
         if (nbtEnd != -1) {
            ret.setString("nbt", value.substring(nbtStart, nbtEnd + 1));
         }
      }

      return ret;
   }

   private static void convertBlockStatePredicates(
      ConverterItemStackToDataComponents.TransientItemStack item, TypeUtil<?> type, String tagKey, String componentKey, boolean hideInTooltip
   ) {
      ListType blocks = item.tagRemoveListUnchecked(tagKey);
      if (blocks != null) {
         MapType blockPredicates = type.createEmptyMap();
         item.componentSetMap(componentKey, blockPredicates);
         if (hideInTooltip) {
            blockPredicates.setBoolean("show_in_tooltip", false);
         }

         ListType predicates = type.createEmptyList();
         blockPredicates.setList("predicates", predicates);
         int i = 0;

         for (int len = blocks.size(); i < len; i++) {
            Object block = blocks.getGeneric(i);
            if (block instanceof String blockString) {
               MapType predicate = convertBlockStatePredicate(blockString, type);
               predicates.addMap(predicate);
            } else {
               predicates.addGeneric(block);
            }
         }
      }
   }

   private static void convertAdventureMode(ConverterItemStackToDataComponents.TransientItemStack item, TypeUtil<?> type, int flags) {
      convertBlockStatePredicates(item, type, "CanDestroy", "minecraft:can_break", (flags & 8) != 0);
      convertBlockStatePredicates(item, type, "CanPlaceOn", "minecraft:can_place_on", (flags & 16) != 0);
   }

   private static void copy(MapType src, String srcKey, MapType dst, String dstKey) {
      if (src != null && dst != null) {
         Object srcValue = src.getGeneric(srcKey);
         if (srcValue != null) {
            dst.setGeneric(dstKey, srcValue);
         }
      }
   }

   private static MapType convertAttribute(Object inputGeneric, TypeUtil<?> type) {
      MapType input = inputGeneric instanceof MapType casted ? casted : null;
      MapType ret = type.createEmptyMap();
      ret.setString("name", "");
      ret.setDouble("amount", 0.0);
      ret.setString("operation", "add_value");
      copy(input, "AttributeName", ret, "type");
      copy(input, "Slot", ret, "slot");
      copy(input, "UUID", ret, "uuid");
      copy(input, "Name", ret, "name");
      copy(input, "Amount", ret, "amount");
      if (input != null && input.hasKey("Operation")) {
         ret.setString("operation", switch (input.getInt("Operation", 0)) {
            case 1 -> "add_multiplied_base";
            case 2 -> "add_multiplied_total";
            default -> "add_value";
         });
      }

      return ret;
   }

   private static void convertAttributes(ConverterItemStackToDataComponents.TransientItemStack item, TypeUtil<?> type, int flags) {
      ListType attributes = item.tagRemoveListUnchecked("AttributeModifiers");
      ListType newAttributes = type.createEmptyList();
      if (attributes != null) {
         int i = 0;

         for (int len = attributes.size(); i < len; i++) {
            newAttributes.addMap(convertAttribute(attributes.getGeneric(i), type));
         }
      }

      if (newAttributes.size() > 0) {
         MapType newModifiers = type.createEmptyMap();
         item.componentSetMap("minecraft:attribute_modifiers", newModifiers);
         newModifiers.setList("modifiers", newAttributes);
         boolean hideModifiers = (flags & 2) != 0;
         if (hideModifiers) {
            newModifiers.setBoolean("show_in_tooltip", false);
         }
      }
   }

   private static void convertMap(ConverterItemStackToDataComponents.TransientItemStack item, TypeUtil<?> type) {
      item.tagMigrateToComponent("map", "minecraft:map_id");
      ListType decorations = item.tagRemoveListUnchecked("Decorations");
      if (decorations != null) {
         MapType newDecorations = type.createEmptyMap();
         int i = 0;

         for (int len = decorations.size(); i < len; i++) {
            MapType decoration = decorations.getGeneric(i) instanceof MapType casted ? casted : null;
            String id = decoration == null ? "" : decoration.getString("id", "");
            if (!newDecorations.hasKey(id)) {
               int typeId = decoration == null ? 0 : decoration.getInt("type", 0);
               double x = decoration == null ? 0.0 : decoration.getDouble("x", 0.0);
               double z = decoration == null ? 0.0 : decoration.getDouble("z", 0.0);
               float rot = decoration == null ? 0.0F : (float)decoration.getDouble("rot", 0.0);
               MapType newDecoration = type.createEmptyMap();
               newDecorations.setMap(id, newDecoration);
               newDecoration.setString("type", convertMapDecorationId(typeId));
               newDecoration.setDouble("x", x);
               newDecoration.setDouble("z", z);
               newDecoration.setFloat("rotation", rot);
            }
         }

         if (!newDecorations.isEmpty()) {
            item.componentSetMap("minecraft:map_decorations", newDecorations);
         }
      }
   }

   private static void convertPotion(ConverterItemStackToDataComponents.TransientItemStack item, TypeUtil<?> type) {
      MapType potionContents = type.createEmptyMap();
      String potion = item.tagRemoveString("Potion");
      if (potion != null && !"minecraft:empty".equals(potion)) {
         potionContents.setString("potion", potion);
      }

      item.migrateTagTo("CustomPotionColor", potionContents, "custom_color");
      item.migrateTagTo("custom_potion_effects", potionContents, "custom_effects");
      if (!potionContents.isEmpty()) {
         item.componentSetMap("minecraft:potion_contents", potionContents);
      }
   }

   private static MapType makeFilteredText(String raw, String filtered, TypeUtil<?> type) {
      MapType ret = type.createEmptyMap();
      ret.setString("raw", raw);
      if (filtered != null) {
         ret.setString("filtered", filtered);
      }

      return ret;
   }

   private static ListType convertBookPages(ConverterItemStackToDataComponents.TransientItemStack item, TypeUtil<?> type) {
      ListType oldPages = item.tagRemoveListUnchecked("pages");
      MapType filteredPages = item.tagRemoveMap("filtered_pages");
      if (oldPages != null && oldPages.size() != 0) {
         ListType ret = type.createEmptyList();
         int i = 0;

         for (int len = oldPages.size(); i < len; i++) {
            String page = oldPages.getGeneric(i) instanceof String str ? str : "";
            String filtered = filteredPages == null ? null : filteredPages.getString(Integer.toString(i));
            ret.addMap(makeFilteredText(page, filtered, type));
         }

         return ret;
      } else {
         return null;
      }
   }

   private static void convertWritableBook(ConverterItemStackToDataComponents.TransientItemStack item, TypeUtil<?> type) {
      ListType pages = convertBookPages(item, type);
      if (pages != null) {
         MapType bookContent = type.createEmptyMap();
         item.componentSetMap("minecraft:writable_book_content", bookContent);
         bookContent.setList("pages", pages);
      }
   }

   private static void convertWrittenBook(ConverterItemStackToDataComponents.TransientItemStack item, TypeUtil<?> type) {
      ListType pages = convertBookPages(item, type);
      MapType bookContent = type.createEmptyMap();
      item.componentSetMap("minecraft:written_book_content", bookContent);
      if (pages != null) {
         bookContent.setList("pages", pages);
      }

      String title = item.tagRemoveString("title", "");
      String filteredTitle = item.tagRemoveString("filtered_title");
      bookContent.setMap("title", makeFilteredText(title, filteredTitle, type));
      bookContent.setString("author", item.tagRemoveString("author", ""));
      item.migrateTagTo("resolved", bookContent, "resolved");
      item.migrateTagTo("generation", bookContent, "generation");
   }

   private static void convertMobBucket(ConverterItemStackToDataComponents.TransientItemStack item, TypeUtil<?> type) {
      MapType bucketEntityData = type.createEmptyMap();

      for (String oldKey : BUCKETED_MOB_TAGS) {
         item.migrateTagTo(oldKey, bucketEntityData, oldKey);
      }

      if (!bucketEntityData.isEmpty()) {
         item.componentSetMap("minecraft:bucket_entity_data", bucketEntityData);
      }
   }

   private static void convertCompass(ConverterItemStackToDataComponents.TransientItemStack item, TypeUtil<?> type) {
      Object lodestonePos = item.tagRemoveGeneric("LodestonePos");
      Object lodestoneDim = item.tagRemoveGeneric("LodestoneDimension");
      if (lodestonePos != null || lodestoneDim != null) {
         MapType lodestoneTracker = type.createEmptyMap();
         item.componentSetMap("minecraft:lodestone_tracker", lodestoneTracker);
         if (lodestonePos != null && lodestoneDim != null) {
            MapType target = type.createEmptyMap();
            lodestoneTracker.setMap("target", target);
            target.setGeneric("pos", lodestonePos);
            target.setGeneric("dimension", lodestoneDim);
         }

         boolean tracked = item.tagRemoveBoolean("LodestoneTracked", true);
         if (!tracked) {
            lodestoneTracker.setBoolean("tracked", false);
         }
      }
   }

   private static void convertFireworkExplosion(Object inputGeneric) {
      if (inputGeneric instanceof MapType input) {
         RenameHelper.renameSingle(input, "Colors", "colors");
         RenameHelper.renameSingle(input, "FadeColors", "fade_colors");
         RenameHelper.renameSingle(input, "Trail", "has_trail");
         RenameHelper.renameSingle(input, "Flicker", "has_twinkle");
         int type = input.getInt("Type", 0);
         input.remove("Type");

         input.setString("shape", switch (type) {
            case 1 -> "large_ball";
            case 2 -> "star";
            case 3 -> "creeper";
            case 4 -> "burst";
            default -> "small_ball";
         });
      }
   }

   private static void convertFireworkRocket(ConverterItemStackToDataComponents.TransientItemStack item, TypeUtil<?> type) {
      Object fireworksGeneric = item.tag.getGeneric("Fireworks");
      if (fireworksGeneric != null) {
         if (!(fireworksGeneric instanceof MapType fireworks)) {
            MapType newFireworks = type.createEmptyMap();
            item.componentSetMap("minecraft:fireworks", newFireworks);
            newFireworks.setList("explosions", type.createEmptyList());
            newFireworks.setByte("flight_duration", (byte)0);
         } else {
            MapType newFireworks = type.createEmptyMap();
            item.componentSetMap("minecraft:fireworks", newFireworks);
            int flight = fireworks.getInt("Flight", 0);
            newFireworks.setByte("flight_duration", (byte)flight);
            ListType explosions = fireworks.getListUnchecked("Explosions", type.createEmptyList());
            newFireworks.setList("explosions", explosions);
            int i = 0;

            for (int len = explosions.size(); i < len; i++) {
               convertFireworkExplosion(explosions.getGeneric(i));
            }

            fireworks.remove("Explosions");
            fireworks.remove("Flight");
            if (fireworks.isEmpty()) {
               item.tag.remove("Fireworks");
            }
         }
      }
   }

   private static Object copyGeneric(Object value, TypeUtil<?> type) {
      if (value == null || value instanceof Number || value instanceof String) {
         return value;
      } else if (value instanceof MapType mapType) {
         return mapType.copy();
      } else if (value instanceof ListType listType) {
         return listType.copy();
      } else {
         ListType dummy = type.createEmptyList();
         dummy.addGeneric(value);
         return dummy.copy().getGeneric(0);
      }
   }

   private static void convertFireworkStar(ConverterItemStackToDataComponents.TransientItemStack item, TypeUtil<?> type) {
      Object explosionGeneric = item.tag.getGeneric("Explosion");
      if (explosionGeneric != null) {
         if (!(explosionGeneric instanceof MapType explosion)) {
            item.componentSetGeneric("minecraft:firework_explosion", copyGeneric(explosionGeneric, type));
         } else {
            MapType explosionCopy = explosion.copy();
            item.componentSetGeneric("minecraft:firework_explosion", explosionCopy);
            convertFireworkExplosion(explosionCopy);
            explosion.remove("Type");
            explosion.remove("Colors");
            explosion.remove("FadeColors");
            explosion.remove("Trail");
            explosion.remove("Flicker");
            if (explosion.isEmpty()) {
               item.tag.remove("Explosion");
            }
         }
      }
   }

   private static boolean isValidPlayerName(String name) {
      if (name.length() > 16) {
         return false;
      }

      int i = 0;

      for (int len = name.length(); i < len; i++) {
         char character = name.charAt(i);
         if (character <= ' ' || character >= 127) {
            return false;
         }
      }

      return true;
   }

   private static ListType convertProperties(MapType properties, TypeUtil<?> type) {
      ListType ret = type.createEmptyList();

      for (String propertyKey : properties.keys()) {
         ListType propertyValues = properties.getListUnchecked(propertyKey);
         if (propertyValues != null) {
            int i = 0;

            for (int len = propertyValues.size(); i < len; i++) {
               MapType property = propertyValues.getGeneric(i) instanceof MapType casted ? casted : null;
               String value = property == null ? "" : property.getString("Value", "");
               String signature = property == null ? null : property.getString("Signature");
               MapType newProperty = type.createEmptyMap();
               ret.addMap(newProperty);
               newProperty.setString("name", propertyKey);
               newProperty.setString("value", value);
               if (signature != null) {
                  newProperty.setString("signature", signature);
               }
            }
         }
      }

      return ret;
   }

   public static MapType convertProfile(Object inputGeneric, TypeUtil<?> type) {
      MapType ret = type.createEmptyMap();
      if (inputGeneric instanceof String name) {
         if (!isValidPlayerName(name)) {
            return ret;
         }

         ret.setString("name", name);
         return ret;
      } else {
         MapType input = inputGeneric instanceof MapType casted ? casted : null;
         String name = input == null ? "" : input.getString("Name", "");
         if (isValidPlayerName(name)) {
            ret.setString("name", name);
         }

         Object id = input == null ? null : input.getGeneric("Id");
         if (id != null) {
            ret.setGeneric("id", id);
         }

         MapType properties = input == null ? null : input.getMap("Properties");
         if (properties != null && !properties.isEmpty()) {
            ret.setList("properties", convertProperties(properties, type));
         }

         return ret;
      }
   }

   private static void convertSukll(ConverterItemStackToDataComponents.TransientItemStack item, TypeUtil<?> type) {
      Object skullOwnerGeneric = item.tagRemoveGeneric("SkullOwner");
      if (skullOwnerGeneric != null) {
         item.componentSetMap("minecraft:profile", convertProfile(skullOwnerGeneric, type));
      }
   }

   public static MapType convertItem(MapType input) {
      if (input.hasKey("id", ObjectType.STRING) && input.hasKey("Count", ObjectType.NUMBER)) {
         TypeUtil<?> type = input.getTypeUtil();
         ConverterItemStackToDataComponents.TransientItemStack item = new ConverterItemStackToDataComponents.TransientItemStack(input);
         item.tagMigrateToComponent("Damage", "minecraft:damage", 0);
         item.tagMigrateToComponent("RepairCost", "minecraft:repair_cost", 0);
         item.tagMigrateToComponent("CustomModelData", "minecraft:custom_model_data");
         MapType blockStateProperties = item.tagRemoveMap("BlockStateTag");
         if (blockStateProperties != null) {
            item.componentSetMap("minecraft:block_state", blockStateProperties);
            convertBlockStateProperties(blockStateProperties);
         }

         item.tagMigrateToComponent("EntityTag", "minecraft:entity_data");
         MapType tileEntityTag = item.tagRemoveMap("BlockEntityTag");
         if (tileEntityTag != null) {
            convertTileEntity(tileEntityTag, item);
            if (tileEntityTag.size() > 1 || tileEntityTag.size() == 1 && !tileEntityTag.hasKey("id")) {
               item.componentSetMap("minecraft:block_entity_data", tileEntityTag);
            }
         }

         int flags = item.tagRemoveInt("HideFlags", 0);
         if (item.tagRemoveInt("Unbreakable", 0) != 0) {
            MapType unbreakable = type.createEmptyMap();
            item.componentSetMap("minecraft:unbreakable", unbreakable);
            if ((flags & 4) != 0) {
               unbreakable.setBoolean("show_in_tooltip", false);
            }
         }

         convertEnchantments(item, type, "Enchantments", "minecraft:enchantments", (flags & 1) != 0);
         convertDisplay(item, type, flags);
         convertAdventureMode(item, type, flags);
         convertAttributes(item, type, flags);
         Object trim = item.tagRemoveGeneric("Trim");
         if (trim != null) {
            if ((flags & 128) != 0 && trim instanceof MapType) {
               ((MapType)trim).setBoolean("show_in_tooltip", false);
            }

            item.componentSetGeneric("minecraft:trim", trim);
         }

         if ((flags & 32) != 0) {
            item.componentSetMap("minecraft:hide_additional_tooltip", type.createEmptyMap());
         }

         switch (item.id) {
            case "minecraft:enchanted_book":
               convertEnchantments(item, type, "StoredEnchantments", "minecraft:stored_enchantments", (flags & 32) != 0);
               break;
            case "minecraft:crossbow":
               item.tagRemoveGeneric("Charged");
               item.tagMigrateNonEmptyListToComponent("ChargedProjectiles", "minecraft:charged_projectiles");
               break;
            case "minecraft:bundle":
               item.tagMigrateNonEmptyListToComponent("Items", "minecraft:bundle_contents");
               break;
            case "minecraft:filled_map":
               convertMap(item, type);
               break;
            case "minecraft:potion":
            case "minecraft:splash_potion":
            case "minecraft:lingering_potion":
            case "minecraft:tipped_arrow":
               convertPotion(item, type);
               break;
            case "minecraft:writable_book":
               convertWritableBook(item, type);
               break;
            case "minecraft:written_book":
               convertWrittenBook(item, type);
               break;
            case "minecraft:suspicious_stew":
               item.tagMigrateToComponent("effects", "minecraft:suspicious_stew_effects");
               break;
            case "minecraft:debug_stick":
               item.tagMigrateToComponent("DebugProperty", "minecraft:debug_stick_state");
               break;
            case "minecraft:pufferfish_bucket":
            case "minecraft:salmon_bucket":
            case "minecraft:cod_bucket":
            case "minecraft:tropical_fish_bucket":
            case "minecraft:axolotl_bucket":
            case "minecraft:tadpole_bucket":
               convertMobBucket(item, type);
               break;
            case "minecraft:goat_horn":
               item.tagMigrateToComponent("instrument", "minecraft:instrument");
               break;
            case "minecraft:knowledge_book":
               item.tagMigrateToComponent("Recipes", "minecraft:recipes");
               break;
            case "minecraft:compass":
               convertCompass(item, type);
               break;
            case "minecraft:firework_rocket":
               convertFireworkRocket(item, type);
               break;
            case "minecraft:firework_star":
               convertFireworkStar(item, type);
               break;
            case "minecraft:player_head":
               convertSukll(item, type);
         }

         return item.serialize();
      } else {
         return input.copy();
      }
   }

   private ConverterItemStackToDataComponents() {
   }

   static {
      MAP_DECORATION_CONVERSION_TABLE[0] = "player";
      MAP_DECORATION_CONVERSION_TABLE[1] = "frame";
      MAP_DECORATION_CONVERSION_TABLE[2] = "red_marker";
      MAP_DECORATION_CONVERSION_TABLE[3] = "blue_marker";
      MAP_DECORATION_CONVERSION_TABLE[4] = "target_x";
      MAP_DECORATION_CONVERSION_TABLE[5] = "target_point";
      MAP_DECORATION_CONVERSION_TABLE[6] = "player_off_map";
      MAP_DECORATION_CONVERSION_TABLE[7] = "player_off_limits";
      MAP_DECORATION_CONVERSION_TABLE[8] = "mansion";
      MAP_DECORATION_CONVERSION_TABLE[9] = "monument";
      MAP_DECORATION_CONVERSION_TABLE[10] = "banner_white";
      MAP_DECORATION_CONVERSION_TABLE[11] = "banner_orange";
      MAP_DECORATION_CONVERSION_TABLE[12] = "banner_magenta";
      MAP_DECORATION_CONVERSION_TABLE[13] = "banner_light_blue";
      MAP_DECORATION_CONVERSION_TABLE[14] = "banner_yellow";
      MAP_DECORATION_CONVERSION_TABLE[15] = "banner_lime";
      MAP_DECORATION_CONVERSION_TABLE[16] = "banner_pink";
      MAP_DECORATION_CONVERSION_TABLE[17] = "banner_gray";
      MAP_DECORATION_CONVERSION_TABLE[18] = "banner_light_gray";
      MAP_DECORATION_CONVERSION_TABLE[19] = "banner_cyan";
      MAP_DECORATION_CONVERSION_TABLE[20] = "banner_purple";
      MAP_DECORATION_CONVERSION_TABLE[21] = "banner_blue";
      MAP_DECORATION_CONVERSION_TABLE[22] = "banner_brown";
      MAP_DECORATION_CONVERSION_TABLE[23] = "banner_green";
      MAP_DECORATION_CONVERSION_TABLE[24] = "banner_red";
      MAP_DECORATION_CONVERSION_TABLE[25] = "banner_black";
      MAP_DECORATION_CONVERSION_TABLE[26] = "red_x";
      MAP_DECORATION_CONVERSION_TABLE[27] = "village_desert";
      MAP_DECORATION_CONVERSION_TABLE[28] = "village_plains";
      MAP_DECORATION_CONVERSION_TABLE[29] = "village_savanna";
      MAP_DECORATION_CONVERSION_TABLE[30] = "village_snowy";
      MAP_DECORATION_CONVERSION_TABLE[31] = "village_taiga";
      MAP_DECORATION_CONVERSION_TABLE[32] = "jungle_temple";
      MAP_DECORATION_CONVERSION_TABLE[33] = "swamp_hut";
   }

   private static final class TransientItemStack {
      private final String id;
      private final int count;
      private final MapType components;
      private final MapType tag;
      private final MapType root;

      public TransientItemStack(MapType root) {
         this.id = root.getString("id");
         this.count = root.getInt("Count");
         TypeUtil<?> type = root.getTypeUtil();
         this.components = type.createEmptyMap();
         MapType rootCopy = root.copy();
         MapType tag = rootCopy.getMap("tag");
         rootCopy.remove("id");
         rootCopy.remove("Count");
         rootCopy.remove("tag");
         this.tag = tag == null ? type.createEmptyMap() : tag;
         this.root = rootCopy;
      }

      public void migrateTagTo(String tagKey, MapType dst, String dstKey) {
         Object value = this.tag.getGeneric(tagKey);
         if (value != null) {
            this.tag.remove(tagKey);
            dst.setGeneric(dstKey, value);
         }
      }

      public String tagRemoveString(String key) {
         String ret = this.tag.getString(key);
         this.tag.remove(key);
         return ret;
      }

      public String tagRemoveString(String key, String dfl) {
         String ret = this.tag.getString(key, dfl);
         this.tag.remove(key);
         return ret;
      }

      public ListType tagRemoveListUnchecked(String key) {
         ListType ret = this.tag.getListUnchecked(key);
         this.tag.remove(key);
         return ret;
      }

      public ListType tagRemoveList(String key, ObjectType listType) {
         ListType ret = this.tag.getList(key, listType);
         this.tag.remove(key);
         return ret;
      }

      public MapType tagRemoveMap(String key) {
         MapType ret = this.tag.getMap(key);
         this.tag.remove(key);
         return ret;
      }

      public boolean tagRemoveBoolean(String key, boolean dfl) {
         boolean ret = this.tag.getBoolean(key, dfl);
         this.tag.remove(key);
         return ret;
      }

      public int tagRemoveInt(String key, int dfl) {
         int ret = this.tag.getInt(key, dfl);
         this.tag.remove(key);
         return ret;
      }

      public Object tagRemoveGeneric(String key) {
         Object ret = this.tag.getGeneric(key);
         if (ret != null) {
            this.tag.remove(key);
            return ret;
         } else {
            return ret;
         }
      }

      public void tagMigrateToComponent(String tagKey, String componentKey) {
         Object value = this.tag.getGeneric(tagKey);
         if (value != null) {
            this.tag.remove(tagKey);
            this.components.setGeneric(componentKey, value);
         }
      }

      public void tagMigrateNonEmptyListToComponent(String tagKey, String componentKey) {
         Object value = this.tag.getGeneric(tagKey);
         if (value != null) {
            this.tag.remove(tagKey);
            if (!(value instanceof ListType list && list.size() <= 0)) {
               this.components.setGeneric(componentKey, value);
            }
         }
      }

      public void tagMigrateToComponent(String tagKey, String componentKey, int defaultComponent) {
         int value = this.tag.getInt(tagKey, defaultComponent);
         this.tag.remove(tagKey);
         if (value != defaultComponent) {
            this.components.setGeneric(componentKey, value);
         }
      }

      public void componentSetBoolean(String key, boolean value) {
         this.components.setBoolean(key, value);
      }

      public void componentSetString(String key, String value) {
         this.components.setString(key, value);
      }

      public void componentSetList(String key, ListType value) {
         this.components.setList(key, value);
      }

      public void componentSetMap(String key, MapType value) {
         this.components.setMap(key, value);
      }

      public void componentSetGeneric(String key, Object value) {
         this.components.setGeneric(key, value);
      }

      public MapType serialize() {
         MapType ret = this.components.getTypeUtil().createEmptyMap();
         ret.setString("id", this.id);
         ret.setInt("count", this.count);
         if (!this.tag.isEmpty()) {
            this.components.setMap("minecraft:custom_data", this.tag);
         }

         if (!this.components.isEmpty()) {
            ret.setMap("components", this.components);
         }

         if (!this.root.isEmpty()) {
            for (String key : this.root.keys()) {
               if (!ret.hasKey(key)) {
                  ret.setGeneric(key, this.root.getGeneric(key));
               }
            }
         }

         return ret;
      }
   }
}
