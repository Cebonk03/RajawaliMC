package ca.spottedleaf.dataconverter.minecraft.walkers.generic;

import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;

public final class WalkerUtils {
   public static void convert(MCDataType type, MapType data, String path, long fromVersion, long toVersion) {
      if (data != null) {
         MapType map = data.getMap(path);
         if (map != null) {
            MapType replace = type.convert(map, fromVersion, toVersion);
            if (replace != null) {
               data.setMap(path, replace);
            }
         }
      }
   }

   public static void convertList(MCDataType type, MapType data, String path, long fromVersion, long toVersion) {
      if (data != null) {
         ListType list = data.getListUnchecked(path);
         if (list != null) {
            int i = 0;

            for (int len = list.size(); i < len; i++) {
               MapType listVal = list.getMap(i, null);
               if (listVal != null) {
                  MapType replace = type.convert(listVal, fromVersion, toVersion);
                  if (replace != null) {
                     list.setMap(i, replace);
                  }
               }
            }
         }
      }
   }

   public static void convertListPath(MCDataType type, MapType data, String listPath, String elementPath, long fromVersion, long toVersion) {
      if (data != null) {
         ListType list = data.getListUnchecked(listPath);
         if (list != null) {
            int i = 0;

            for (int len = list.size(); i < len; i++) {
               convert(type, list.getMap(i, null), elementPath, fromVersion, toVersion);
            }
         }
      }
   }

   public static void convertListPath(
      MCDataType type, MapType data, String listPath, String elementPath1, String elementPath2, long fromVersion, long toVersion
   ) {
      if (data != null) {
         ListType list = data.getListUnchecked(listPath);
         if (list != null) {
            int i = 0;

            for (int len = list.size(); i < len; i++) {
               MapType listVal = list.getMap(i, null);
               if (listVal != null) {
                  convert(type, listVal.getMap(elementPath1), elementPath2, fromVersion, toVersion);
               }
            }
         }
      }
   }

   public static void convert(DataType<Object, Object> type, MapType data, String path, long fromVersion, long toVersion) {
      if (data != null) {
         Object value = data.getGeneric(path);
         if (value != null) {
            Object converted = type.convert(value, fromVersion, toVersion);
            if (converted != null) {
               data.setGeneric(path, converted);
            }
         }
      }
   }

   public static void convert(DataType<Object, Object> type, ListType data, long fromVersion, long toVersion) {
      if (data != null) {
         int i = 0;

         for (int len = data.size(); i < len; i++) {
            Object value = data.getGeneric(i);
            Object converted = type.convert(value, fromVersion, toVersion);
            if (converted != null) {
               data.setGeneric(i, converted);
            }
         }
      }
   }

   public static void convertList(DataType<Object, Object> type, MapType data, String path, long fromVersion, long toVersion) {
      if (data != null) {
         ListType list = data.getListUnchecked(path);
         if (list != null) {
            convert(type, list, fromVersion, toVersion);
         }
      }
   }

   public static void convertListPath(DataType<Object, Object> type, MapType data, String listPath, String elementPath, long fromVersion, long toVersion) {
      if (data != null) {
         ListType list = data.getListUnchecked(listPath);
         if (list != null) {
            int i = 0;

            for (int len = list.size(); i < len; i++) {
               convert(type, list.getMap(i, null), elementPath, fromVersion, toVersion);
            }
         }
      }
   }

   public static void convertListPath(
      DataType<Object, Object> type, MapType data, String listPath, String elementPath1, String elementPath2, long fromVersion, long toVersion
   ) {
      if (data != null) {
         ListType list = data.getListUnchecked(listPath);
         if (list != null) {
            int i = 0;

            for (int len = list.size(); i < len; i++) {
               MapType listVal = list.getMap(i, null);
               if (listVal != null) {
                  convert(type, listVal.getMap(elementPath1), elementPath2, fromVersion, toVersion);
               }
            }
         }
      }
   }

   public static void convertKeys(DataType<Object, Object> type, MapType data, String path, long fromVersion, long toVersion) {
      if (data != null) {
         MapType map = data.getMap(path);
         if (map != null) {
            convertKeys(type, map, fromVersion, toVersion);
         }
      }
   }

   public static void convertKeys(DataType<Object, Object> type, MapType data, long fromVersion, long toVersion) {
      if (data != null) {
         RenameHelper.renameKeys(data, input -> (String)type.convert(input, fromVersion, toVersion));
      }
   }

   public static void convertValues(MCDataType type, MapType data, String path, long fromVersion, long toVersion) {
      if (data != null) {
         convertValues(type, data.getMap(path), fromVersion, toVersion);
      }
   }

   public static void convertValues(MCDataType type, MapType data, long fromVersion, long toVersion) {
      if (data != null) {
         for (String key : data.keys()) {
            MapType value = data.getMap(key);
            if (value != null) {
               MapType replace = type.convert(value, fromVersion, toVersion);
               if (replace != null) {
                  data.setMap(key, replace);
               }
            }
         }
      }
   }
}
