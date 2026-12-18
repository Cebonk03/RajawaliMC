package ca.spottedleaf.dataconverter.minecraft.walkers.generic;

import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.types.MapType;

public class DataWalkerTypePaths<T, R> implements DataWalker<MapType> {
   protected final DataType<T, R> type;
   protected final String[] paths;

   public DataWalkerTypePaths(DataType<T, R> type, String... paths) {
      this.type = type;
      this.paths = paths;
   }

   public final MapType walk(MapType data, long fromVersion, long toVersion) {
      for (String path : this.paths) {
         Object current = data.getGeneric(path);
         if (current != null) {
            Object converted = this.type.convert((T)current, fromVersion, toVersion);
            if (converted != null) {
               data.setGeneric(path, converted);
            }
         }
      }

      return null;
   }
}
