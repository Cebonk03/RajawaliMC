package ca.spottedleaf.dataconverter.types.json;

import ca.spottedleaf.dataconverter.minecraft.converters.helpers.CopyHelper;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.TypeUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.math.BigDecimal;
import java.util.Map.Entry;

public final class JsonTypeUtil implements TypeUtil<JsonElement> {
   private final boolean compressed;

   public JsonTypeUtil(boolean compressed) {
      this.compressed = compressed;
   }

   public boolean isCompressed() {
      return this.compressed;
   }

   @Override
   public ListType createEmptyList() {
      return new JsonListType(this.compressed);
   }

   @Override
   public MapType createEmptyMap() {
      return new JsonMapType(this.compressed);
   }

   @Override
   public Object convertTo(Object valueGeneric, TypeUtil<?> to) {
      if (valueGeneric == null || valueGeneric instanceof String || valueGeneric instanceof Boolean) {
         return valueGeneric;
      }

      if (valueGeneric instanceof Number number) {
         if (CopyHelper.sanitizeNumber(number) == null) {
            throw new IllegalStateException("Unknown type: " + number);
         } else {
            return number;
         }
      } else if (valueGeneric instanceof JsonListType listType) {
         return convertJson(to, listType.array, this.compressed);
      } else if (valueGeneric instanceof JsonMapType mapType) {
         return convertJson(to, mapType.map, this.compressed);
      } else {
         throw new IllegalStateException("Unknown type: " + valueGeneric);
      }
   }

   public Object convertFromBaseToGeneric(JsonElement input, TypeUtil<?> to) {
      return convertJsonToGeneric(to, input, this.compressed);
   }

   public Object baseToGeneric(JsonElement input) {
      if (input == null) {
         return null;
      } else if (input instanceof JsonObject jsonObject) {
         return new JsonMapType(jsonObject, this.compressed);
      } else if (input instanceof JsonArray array) {
         return new JsonListType(array, this.compressed);
      } else if (input instanceof JsonNull) {
         return null;
      } else {
         JsonPrimitive primitive = (JsonPrimitive)input;
         if (primitive.isBoolean()) {
            return primitive.getAsBoolean();
         } else if (primitive.isNumber()) {
            Number number = CopyHelper.sanitizeNumber(primitive.getAsNumber());
            return number != null ? number : convertBDToGeneric(primitive.getAsBigDecimal());
         } else if (primitive.isString()) {
            return primitive.getAsString();
         } else {
            throw new IllegalStateException("Unrecognized type " + input);
         }
      }
   }

   public JsonElement genericToBase(Object input) {
      if (input == null) {
         return JsonNull.INSTANCE;
      } else if (input instanceof JsonMapType mapType) {
         return mapType.map;
      } else if (input instanceof JsonListType listType) {
         return listType.array;
      } else if (input instanceof Boolean bool) {
         return new JsonPrimitive(bool);
      } else if (input instanceof Number number) {
         return new JsonPrimitive(number);
      } else if (input instanceof String string) {
         return new JsonPrimitive(string);
      } else {
         throw new IllegalStateException("Unrecognized type " + input);
      }
   }

   private static Number convertBDToGeneric(BigDecimal input) {
      try {
         long l = input.longValueExact();
         byte b = (byte)l;
         short s = (short)l;
         int i = (int)l;
         if (b == l) {
            return b;
         } else if (s == l) {
            return s;
         } else {
            return i == l ? i : l;
         }
      } catch (ArithmeticException ex) {
         double d = input.doubleValue();
         float f = (float)d;
         return f == d ? Float.valueOf(f).floatValue() : Double.valueOf(d);
      }
   }

   private static Object convertJsonToGeneric(TypeUtil<?> to, JsonElement element, boolean compressed) {
      if (element == null) {
         return null;
      } else if (element instanceof JsonObject jsonObject) {
         return convertJson(to, jsonObject, compressed);
      } else if (element instanceof JsonArray array) {
         return convertJson(to, array, compressed);
      } else if (element instanceof JsonNull) {
         return null;
      } else {
         JsonPrimitive primitive = (JsonPrimitive)element;
         if (primitive.isBoolean()) {
            return primitive.getAsBoolean();
         } else if (primitive.isNumber()) {
            Number number = CopyHelper.sanitizeNumber(primitive.getAsNumber());
            return number != null ? number : convertBDToGeneric(primitive.getAsBigDecimal());
         } else if (primitive.isString()) {
            return primitive.getAsString();
         } else {
            throw new IllegalStateException("Unrecognized type " + element);
         }
      }
   }

   private static MapType convertJson(TypeUtil<?> to, JsonObject json, boolean compressed) {
      MapType ret = to.createEmptyMap();

      for (Entry<String, JsonElement> entry : json.entrySet()) {
         Object obj = convertJsonToGeneric(to, entry.getValue(), compressed);
         if (obj != null) {
            ret.setGeneric(entry.getKey(), obj);
         }
      }

      return ret;
   }

   private static ListType convertJson(TypeUtil<?> to, JsonArray json, boolean compressed) {
      ListType ret = to.createEmptyList();
      int i = 0;

      for (int len = json.size(); i < len; i++) {
         ret.addGeneric(convertJsonToGeneric(to, json.get(i), compressed));
      }

      return ret;
   }
}
