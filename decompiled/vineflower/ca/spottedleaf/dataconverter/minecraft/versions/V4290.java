package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.TypeUtil;
import ca.spottedleaf.dataconverter.types.Types;
import ca.spottedleaf.dataconverter.types.nbt.NBTMapType;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.nbt.TagParser;
import org.slf4j.Logger;

public final class V4290 {
   public static final int VERSION = 4290;
   private static final Logger LOGGER = LogUtils.getLogger();

   private static void convertNestedList(ListType components) {
      if (components != null) {
         int i = 0;

         for (int len = components.size(); i < len; i++) {
            convertNested(components.getGeneric(i));
         }
      }
   }

   private static void convertNested(Object component) {
      if (component instanceof ListType listType) {
         convertNestedList(listType);
      } else if (component instanceof MapType root) {
         convertLegacyHover(root);
         convertNestedList(root.getListUnchecked("extra"));
         convertNested(root.getGeneric("separator"));
         MapType hoverEvent = root.getMap("hoverEvent");
         if (hoverEvent != null) {
            switch (hoverEvent.getString("action", "")) {
               case "show_text":
                  convertNested(hoverEvent.getGeneric("contents"));
               case "show_item":
               default:
                  break;
               case "show_entity":
                  convertNested(hoverEvent.getGeneric("name"));
            }
         }
      }
   }

   private static void convertLegacyHover(MapType textComponent) {
      TypeUtil<?> typeUtil = textComponent.getTypeUtil();
      MapType hoverEvent = textComponent.getMap("hoverEvent");
      if (hoverEvent != null) {
         Object legacyValue = hoverEvent.getGeneric("value");
         if (legacyValue != null) {
            switch (hoverEvent.getString("action", "")) {
               case "show_text":
                  hoverEvent.remove("value");
                  hoverEvent.setGeneric("contents", legacyValue);
                  break;
               case "show_item":
                  hoverEvent.remove("value");
                  if (legacyValue instanceof String legacyItemStr) {
                     MapType legacyItem;
                     try {
                        legacyItem = new NBTMapType(TagParser.parseCompoundFully(legacyItemStr));
                     } catch (Exception ex) {
                        LOGGER.error("Failed to parse SNBT for legacy item HoverEvent: " + legacyItemStr, ex);
                        break;
                     }

                     hoverEvent.setMap("contents", legacyItem);
                  } else {
                     LOGGER.error("Legacy HoverEvent with action=show_item has invalid value, expected string: " + legacyValue);
                  }
                  break;
               case "show_entity":
                  hoverEvent.remove("value");
                  if (legacyValue instanceof String legacyEntityStr) {
                     MapType legacyEntity;
                     try {
                        legacyEntity = new NBTMapType(TagParser.parseCompoundFully(legacyEntityStr));
                     } catch (Exception ex) {
                        LOGGER.error("Failed to parse SNBT for legacy entity HoverEvent: " + legacyEntityStr, ex);
                        return;
                     }

                     MapType newContents = typeUtil.createEmptyMap();
                     hoverEvent.setMap("contents", newContents);
                     String name = legacyEntity.getString("name");
                     if (name != null) {
                        newContents.setString("name", name);
                     }

                     String type = legacyEntity.getString("type");
                     if (type != null) {
                        newContents.setString("type", type);
                     }

                     String id = legacyEntity.getString("id");
                     if (id != null) {
                        newContents.setString("id", id);
                     }
                  } else {
                     LOGGER.error("Legacy HoverEvent with action=show_entity has invalid value, expected string: " + legacyValue);
                  }
            }
         }
      }
   }

   private static void directWalkComponentList(ListType list, long fromVersion, long toVersion) {
      int i = 0;

      for (int len = list.size(); i < len; i++) {
         directWalkComponent(list.getGeneric(i), fromVersion, toVersion);
      }
   }

   private static void directWalkComponent(Object input, long fromVersion, long toVersion) {
      if (input instanceof ListType listType) {
         directWalkComponentList(listType, fromVersion, toVersion);
      } else if (input instanceof MapType root) {
         ListType extra = root.getListUnchecked("extra");
         if (extra != null) {
            directWalkComponentList(extra, fromVersion, toVersion);
         }

         Object separator = root.getGeneric("separator");
         if (separator != null) {
            directWalkComponent(separator, fromVersion, toVersion);
         }

         MapType clickEvent = root.getMap("clickEvent");
         if (clickEvent != null) {
            switch (clickEvent.getString("action", "")) {
               case "run_command":
               case "suggest_command":
                  WalkerUtils.convert(MCTypeRegistry.DATACONVERTER_CUSTOM_TYPE_COMMAND, clickEvent, "value", fromVersion, toVersion);
            }
         }

         MapType hoverEvent = root.getMap("hoverEvent");
         if (hoverEvent != null) {
            switch (hoverEvent.getString("action", "")) {
               case "show_text":
                  Object contents = hoverEvent.getGeneric("contents");
                  if (contents != null) {
                     directWalkComponent(contents, fromVersion, toVersion);
                  }
                  break;
               case "show_item":
                  if (hoverEvent.hasKey("contents", ObjectType.STRING)) {
                     WalkerUtils.convert(MCTypeRegistry.ITEM_NAME, hoverEvent, "contents", fromVersion, toVersion);
                  } else {
                     WalkerUtils.convert(MCTypeRegistry.ITEM_STACK, hoverEvent, "contents", fromVersion, toVersion);
                  }
                  break;
               case "show_entity":
                  WalkerUtils.convert(MCTypeRegistry.ENTITY_NAME, hoverEvent, "type", fromVersion, toVersion);
                  Object name = hoverEvent.getGeneric("name");
                  if (name != null) {
                     directWalkComponent(name, fromVersion, toVersion);
                  }
            }
         }
      }
   }

   public static void register() {
      MCTypeRegistry.TEXT_COMPONENT.addStructureConverter(new DataConverter<Object, Object>(4290) {
         @Override
         public Object convert(Object data, long sourceVersion, long toVersion) {
            if (data instanceof ListType) {
               return null;
            } else if (data instanceof MapType) {
               return null;
            } else if (data instanceof Number number) {
               return number.toString();
            } else if (data instanceof Boolean bool) {
               return bool.toString();
            } else if (data instanceof String unparsedJson) {
               try {
                  JsonElement json = JsonParser.parseString(unparsedJson);
                  if (!json.isJsonNull()) {
                     Object generic = Types.JSON.convertFromBaseToGeneric(json, Types.NBT);

                     Object ret = switch (generic) {
                        case Number nt -> nt.toString();
                        case Boolean bt -> bt.toString();
                        case String s -> s;
                        case ListType lt -> lt;
                        case MapType ct -> ct;
                        case byte[] bt -> throw new IllegalStateException("Unexpected byte[] output from JsonTypeUtil");
                        case int[] it -> throw new IllegalStateException("Unexpected int[] output from JsonTypeUtil");
                        case long[] lt -> throw new IllegalStateException("Unexpected long[] output from JsonTypeUtil");
                        default -> throw new IllegalStateException("Unknown nbt type: " + generic);
                     };
                     V4290.convertNested(ret);
                     V4290.directWalkComponent(ret, sourceVersion, toVersion);
                     return ret;
                  }
               } catch (JsonParseException ex) {
                  V4290.LOGGER.error("Failed to convert json to nbt: " + unparsedJson, ex);
               }

               return null;
            } else {
               throw new IllegalArgumentException("Wrong type for text component: " + data);
            }
         }
      });
      MCTypeRegistry.TEXT_COMPONENT.addStructureWalker(4290, 1, (input, fromVersion, toVersion) -> {
         if (input instanceof ListType listType) {
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, listType, fromVersion, toVersion);
         } else if (input instanceof MapType root) {
            WalkerUtils.convertList(MCTypeRegistry.TEXT_COMPONENT, root, "extra", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, root, "separator", fromVersion, toVersion);
            MapType clickEvent = root.getMap("clickEvent");
            if (clickEvent != null) {
               switch (clickEvent.getString("action", "")) {
                  case "run_command":
                  case "suggest_command":
                     WalkerUtils.convert(MCTypeRegistry.DATACONVERTER_CUSTOM_TYPE_COMMAND, clickEvent, "value", fromVersion, toVersion);
               }
            }

            MapType hoverEvent = root.getMap("hoverEvent");
            if (hoverEvent != null) {
               switch (hoverEvent.getString("action", "")) {
                  case "show_text":
                     WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, hoverEvent, "contents", fromVersion, toVersion);
                     break;
                  case "show_item":
                     if (hoverEvent.hasKey("contents", ObjectType.STRING)) {
                        WalkerUtils.convert(MCTypeRegistry.ITEM_NAME, hoverEvent, "contents", fromVersion, toVersion);
                     } else {
                        WalkerUtils.convert(MCTypeRegistry.ITEM_STACK, hoverEvent, "contents", fromVersion, toVersion);
                     }
                     break;
                  case "show_entity":
                     WalkerUtils.convert(MCTypeRegistry.ENTITY_NAME, hoverEvent, "type", fromVersion, toVersion);
                     WalkerUtils.convert(MCTypeRegistry.TEXT_COMPONENT, hoverEvent, "name", fromVersion, toVersion);
               }
            }
         }

         return null;
      });
   }

   private V4290() {
   }
}
