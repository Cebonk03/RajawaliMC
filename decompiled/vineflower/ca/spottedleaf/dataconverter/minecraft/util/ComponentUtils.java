package ca.spottedleaf.dataconverter.minecraft.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import net.minecraft.util.GsonHelper;

public final class ComponentUtils {
   public static final String EMPTY = createPlainTextComponent("");

   public static String createPlainTextComponent(String text) {
      JsonObject ret = new JsonObject();
      ret.addProperty("text", text);
      return GsonHelper.toStableString(ret);
   }

   public static String createTranslatableComponent(String key) {
      JsonObject ret = new JsonObject();
      ret.addProperty("translate", key);
      return GsonHelper.toStableString(ret);
   }

   public static String retrieveTranslationString(String possibleJson) {
      if (possibleJson == null) {
         return null;
      }

      try {
         return JsonParser.parseString(possibleJson) instanceof JsonObject object && object.get("translate") instanceof JsonPrimitive primitive
            ? primitive.getAsString()
            : null;
      } catch (Exception ex) {
         return null;
      }
   }

   public static String convertFromLenient(String input) {
      if (input == null) {
         return input;
      }

      if (!input.isEmpty() && !input.equals("null")) {
         char firstCharacter = input.charAt(0);
         char lastCharacter = input.charAt(input.length() - 1);
         if (firstCharacter == '"' && lastCharacter == '"' || firstCharacter == '{' && lastCharacter == '}' || firstCharacter == '[' && lastCharacter == ']') {
            try {
               JsonElement json = JsonParser.parseString(input);
               if (json.isJsonPrimitive()) {
                  return createPlainTextComponent(json.getAsString());
               }

               return GsonHelper.toStableString(json);
            } catch (JsonParseException var4) {
            }
         }

         return createPlainTextComponent(input);
      } else {
         return EMPTY;
      }
   }

   public static boolean isValidJson(String input) {
      try {
         JsonParser.parseString(input);
         return true;
      } catch (JsonParseException ex) {
         return false;
      }
   }

   private ComponentUtils() {
   }
}
