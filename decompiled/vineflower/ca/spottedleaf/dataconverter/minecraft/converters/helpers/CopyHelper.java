package ca.spottedleaf.dataconverter.minecraft.converters.helpers;

import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;

public final class CopyHelper {
   public static boolean copy(MapType src, String srcPath, MapType dst, String dstPath) {
      Object val = src.getGeneric(srcPath);
      if (val == null) {
         dst.remove(dstPath);
         return false;
      } else {
         dst.setGeneric(dstPath, copyGeneric(val));
         return true;
      }
   }

   public static boolean move(MapType src, String srcPath, MapType dst, String dstPath) {
      Object val = src.getGeneric(srcPath);
      src.remove(srcPath);
      if (val == null) {
         dst.remove(dstPath);
         return false;
      } else {
         dst.setGeneric(dstPath, val);
         return true;
      }
   }

   public static Number sanitizeNumber(Number input) {
      return switch (input) {
         case Byte b -> b;
         case Short s -> s;
         case Integer i -> i;
         case Long l -> l;
         case Float f -> f;
         case Double d -> d;
         default -> null;
      };
   }

   public static Object copyGeneric(Object value) {
      if (value == null || value instanceof String || value instanceof Boolean) {
         return value;
      }

      if (value instanceof Number number) {
         if (sanitizeNumber(number) == null) {
            throw new IllegalArgumentException("Unknown type: " + value.getClass());
         } else {
            return number;
         }
      } else if (value instanceof MapType mapType) {
         return mapType.copy();
      } else if (value instanceof ListType listType) {
         return listType.copy();
      } else {
         if (value.getClass().isArray()) {
            if (value instanceof byte[] bytes) {
               return bytes.clone();
            }

            if (value instanceof short[] shorts) {
               return shorts.clone();
            }

            if (value instanceof int[] ints) {
               return ints.clone();
            }

            if (value instanceof long[] longs) {
               return longs.clone();
            }
         }

         throw new IllegalArgumentException("Unknown type: " + value.getClass());
      }
   }
}
