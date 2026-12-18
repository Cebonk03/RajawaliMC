package ca.spottedleaf.dataconverter.minecraft.hooks;

import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;

public class DataHookEnforceNamespacedID implements DataHook<MapType, MapType> {
   private final String path;

   public DataHookEnforceNamespacedID() {
      this("id");
   }

   public DataHookEnforceNamespacedID(String path) {
      this.path = path;
   }

   public MapType preHook(MapType data, long fromVersion, long toVersion) {
      NamespaceUtil.enforceForPath(data, this.path);
      return null;
   }

   public MapType postHook(MapType data, long fromVersion, long toVersion) {
      return null;
   }
}
