package ca.spottedleaf.dataconverter.minecraft.hooks;

import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;

public class DataHookValueTypeEnforceNamespaced implements DataHook<Object, Object> {
   @Override
   public Object preHook(Object data, long fromVersion, long toVersion) {
      return data instanceof String string ? NamespaceUtil.correctNamespaceOrNull(string) : null;
   }

   @Override
   public Object postHook(Object data, long fromVersion, long toVersion) {
      return null;
   }
}
