package ca.spottedleaf.dataconverter.minecraft.walkers.generic;

import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;

public class DataWalkerListPaths<T, R> implements DataWalker<MapType> {
   protected final DataType<T, R> type;
   protected final String[] paths;

   public DataWalkerListPaths(DataType<T, R> type, String... paths) {
      this.type = type;
      this.paths = paths;
   }

   public final MapType walk(MapType data, long fromVersion, long toVersion) {
      DataType<T, R> type = this.type;

      for (String path : this.paths) {
         ListType list = data.getListUnchecked(path);
         if (list != null) {
            int i = 0;

            for (int len = list.size(); i < len; i++) {
               Object current = list.getGeneric(i);
               Object converted = type.convert((T)current, fromVersion, toVersion);
               if (converted != null) {
                  list.setGeneric(i, converted);
               }
            }
         }
      }

      return null;
   }
}
