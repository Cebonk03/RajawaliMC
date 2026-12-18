package ca.spottedleaf.dataconverter.minecraft.datatypes;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.MCVersionRegistry;
import ca.spottedleaf.dataconverter.util.Long2ObjectArraySortedMap;
import java.util.ArrayList;
import java.util.List;

public class DynamicDataType extends DataType<Object, Object> {
   public final String name;
   protected final ArrayList<DataConverter<Object, Object>> structureConverters = new ArrayList<>();
   protected final Long2ObjectArraySortedMap<List<DataWalker<Object>>> structureWalkers = new Long2ObjectArraySortedMap<>();
   protected final Long2ObjectArraySortedMap<List<DataHook<Object, Object>>> structureHooks = new Long2ObjectArraySortedMap<>();

   public DynamicDataType(String name) {
      this.name = name;
   }

   public void addStructureConverter(DataConverter<Object, Object> converter) {
      MCVersionRegistry.checkVersion(converter.getEncodedVersion());
      boolean sort = !this.structureConverters.isEmpty() && DataConverter.LOWEST_VERSION_COMPARATOR.compare(this.structureConverters.getLast(), converter) > 0;
      this.structureConverters.add(converter);
      if (sort) {
         this.structureConverters.sort(DataConverter.LOWEST_VERSION_COMPARATOR);
      }
   }

   public void addStructureWalker(int minVersion, DataWalker<Object> walker) {
      this.addStructureWalker(minVersion, 0, walker);
   }

   public void addStructureWalker(int minVersion, int versionStep, DataWalker<Object> walker) {
      this.structureWalkers.computeIfAbsent(DataConverter.encodeVersions(minVersion, versionStep), keyInMap -> new ArrayList<>()).add(walker);
   }

   public void addStructureHook(int minVersion, DataHook<Object, Object> hook) {
      this.addStructureHook(minVersion, 0, hook);
   }

   public void addStructureHook(int minVersion, int versionStep, DataHook<Object, Object> hook) {
      this.structureHooks.computeIfAbsent(DataConverter.encodeVersions(minVersion, versionStep), keyInMap -> new ArrayList<>()).add(hook);
   }

   @Override
   public Object convert(Object data, long fromVersion, long toVersion) {
      Object ret = null;
      List<DataConverter<Object, Object>> converters = this.structureConverters;
      int i = 0;

      for (int len = converters.size(); i < len; i++) {
         DataConverter<Object, Object> converter = converters.get(i);
         long converterVersion = converter.getEncodedVersion();
         if (converterVersion > fromVersion) {
            if (converterVersion > toVersion) {
               break;
            }

            List<DataHook<Object, Object>> hooks = this.structureHooks.getFloor(converterVersion);
            if (hooks != null) {
               int k = 0;

               for (int klen = hooks.size(); k < klen; k++) {
                  Object replace = hooks.get(k).preHook(data, fromVersion, toVersion);
                  if (replace != null) {
                     data = replace;
                     ret = replace;
                  }
               }
            }

            Object replace = converter.convert(data, fromVersion, toVersion);
            if (replace != null) {
               data = replace;
               ret = replace;
            }

            hooks = this.structureHooks.getFloor(toVersion);
            if (hooks != null) {
               int klen = hooks.size();

               for (int k = klen - 1; k >= 0; k--) {
                  Object postReplace = hooks.get(k).postHook(data, fromVersion, toVersion);
                  if (postReplace != null) {
                     data = postReplace;
                     ret = postReplace;
                  }
               }
            }
         }
      }

      List<DataHook<Object, Object>> hooks = this.structureHooks.getFloor(toVersion);
      if (hooks != null) {
         int k = 0;

         for (int klen = hooks.size(); k < klen; k++) {
            Object replace = hooks.get(k).preHook(data, fromVersion, toVersion);
            if (replace != null) {
               data = replace;
               ret = replace;
            }
         }
      }

      List<DataWalker<Object>> walkers = this.structureWalkers.getFloor(toVersion);
      if (walkers != null) {
         int ix = 0;

         for (int len = walkers.size(); ix < len; ix++) {
            Object replace = walkers.get(ix).walk(data, fromVersion, toVersion);
            if (replace != null) {
               data = replace;
               ret = replace;
            }
         }
      }

      if (hooks != null) {
         int klen = hooks.size();

         for (int k = klen - 1; k >= 0; k--) {
            Object postReplace = hooks.get(k).postHook(data, fromVersion, toVersion);
            if (postReplace != null) {
               data = postReplace;
               ret = postReplace;
            }
         }
      }

      return ret;
   }
}
