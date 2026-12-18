package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.TypeUtil;

public final class V4059 {
   private static final int VERSION = 4059;

   public static void register() {
      MCTypeRegistry.DATA_COMPONENTS.addStructureWalker(4059, new DataWalker<MapType>() {
         private static void walkBlockPredicates(MapType root, long fromVersion, long toVersion) {
            if (root.hasKey("blocks", ObjectType.STRING)) {
               WalkerUtils.convert(MCTypeRegistry.BLOCK_NAME, root, "blocks", fromVersion, toVersion);
            } else if (root.hasKey("blocks", ObjectType.LIST)) {
               WalkerUtils.convertList(MCTypeRegistry.BLOCK_NAME, root, "blocks", fromVersion, toVersion);
            }
         }

         public MapType walk(MapType root, long fromVersion, long toVersion) {
            WalkerUtils.convertListPath(MCTypeRegistry.ENTITY, root, "minecraft:bees", "entity_data", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.TILE_ENTITY, root, "minecraft:block_entity_data", fromVersion, toVersion);
            WalkerUtils.convertList(MCTypeRegistry.ITEM_STACK, root, "minecraft:bundle_contents", fromVersion, toVersion);
            MapType canBreak = root.getMap("minecraft:can_break");
            if (canBreak != null) {
               ListType predicates = canBreak.getList("predicates", ObjectType.MAP);
               if (predicates != null) {
                  int i = 0;

                  for (int len = predicates.size(); i < len; i++) {
                     walkBlockPredicates(predicates.getMap(i), fromVersion, toVersion);
                  }
               }

               walkBlockPredicates(canBreak, fromVersion, toVersion);
            }

            MapType canPlaceOn = root.getMap("minecraft:can_place_on");
            if (canPlaceOn != null) {
               ListType predicates = canPlaceOn.getList("predicates", ObjectType.MAP);
               if (predicates != null) {
                  int i = 0;

                  for (int len = predicates.size(); i < len; i++) {
                     walkBlockPredicates(predicates.getMap(i), fromVersion, toVersion);
                  }
               }

               walkBlockPredicates(canPlaceOn, fromVersion, toVersion);
            }

            WalkerUtils.convertList(MCTypeRegistry.ITEM_STACK, root, "minecraft:charged_projectiles", fromVersion, toVersion);
            WalkerUtils.convertListPath(MCTypeRegistry.ITEM_STACK, root, "minecraft:container", "item", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.ENTITY, root, "minecraft:entity_data", fromVersion, toVersion);
            WalkerUtils.convertList(MCTypeRegistry.ITEM_NAME, root, "minecraft:pot_decorations", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.ITEM_STACK, root, "minecraft:use_remainder", fromVersion, toVersion);
            MapType equippable = root.getMap("minecraft:equippable");
            if (equippable != null) {
               WalkerUtils.convert(MCTypeRegistry.ENTITY_NAME, equippable, "allowed_entities", fromVersion, toVersion);
               WalkerUtils.convertList(MCTypeRegistry.ENTITY_NAME, equippable, "allowed_entities", fromVersion, toVersion);
            }

            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, root, "minecraft:custom_name", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, root, "minecraft:item_name", fromVersion, toVersion);
            WalkerUtils.convertList(MCTypeRegistry.TEXT_COMPONENT, root, "minecraft:lore", fromVersion, toVersion);
            MapType writtenBookContent = root.getMap("minecraft:written_book_content");
            if (writtenBookContent != null) {
               ListType pages = writtenBookContent.getListUnchecked("pages");
               if (pages != null) {
                  int i = 0;

                  for (int len = pages.size(); i < len; i++) {
                     Object pageGeneric = pages.getGeneric(i);
                     boolean isNBTFormat = fromVersion >= DataConverter.encodeVersions(4290, 0);
                     if (!(pageGeneric instanceof String) && (!isNBTFormat || !(pageGeneric instanceof ListType))) {
                        if (pageGeneric instanceof MapType mapType) {
                           if (mapType.hasKey("raw") || mapType.hasKey("filtered")) {
                              WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, mapType, "raw", fromVersion, toVersion);
                              WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, mapType, "filtered", fromVersion, toVersion);
                           } else if (isNBTFormat) {
                              Object convertedGeneric = MCTypeRegistry.TEXT_COMPONENT.convert(mapType, fromVersion, toVersion);
                              if (convertedGeneric != null) {
                                 pages.setGeneric(i, convertedGeneric);
                              }
                           }
                        }
                     } else {
                        Object convertedGeneric = MCTypeRegistry.TEXT_COMPONENT.convert(pageGeneric, fromVersion, toVersion);
                        if (convertedGeneric != null) {
                           pages.setGeneric(i, convertedGeneric);
                        }
                     }
                  }
               }
            }

            return null;
         }
      });
      MCTypeRegistry.DATA_COMPONENTS.addStructureConverter(new DataConverter<MapType, MapType>(4059) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            MapType food = data.getMap("minecraft:food");
            if (food == null) {
               return null;
            }

            TypeUtil<?> typeUtil = data.getTypeUtil();
            float eatSeconds = food.getFloat("eat_seconds", 1.6F);
            ListType oldEffects = food.getList("effects", ObjectType.MAP);
            ListType newEffects = typeUtil.createEmptyList();
            if (oldEffects != null) {
               int i = 0;

               for (int len = oldEffects.size(); i < len; i++) {
                  MapType oldEffect = oldEffects.getMap(i);
                  MapType newEffect = typeUtil.createEmptyMap();
                  newEffects.addMap(newEffect);
                  newEffect.setString("type", "minecraft:apply_effects");
                  Object oldEffectEffect = oldEffect.getGeneric("effect");
                  ListType newEffectEffects = typeUtil.createEmptyList();
                  newEffectEffects.addGeneric(oldEffectEffect);
                  newEffect.setList("effects", newEffectEffects);
                  newEffect.setFloat("probability", oldEffect.getFloat("probability", 1.0F));
               }
            }

            Object convertsTo = food.getGeneric("using_converts_to");
            if (convertsTo != null) {
               data.setGeneric("minecraft:use_remainder", convertsTo);
            }

            food.remove("eat_seconds");
            food.remove("effects");
            food.remove("using_converts_to");
            MapType consumable = typeUtil.createEmptyMap();
            data.setMap("minecraft:consumable", consumable);
            consumable.setFloat("consume_seconds", eatSeconds);
            consumable.setList("on_consume_effects", newEffects);
            return null;
         }
      });
   }

   private V4059() {
   }
}
