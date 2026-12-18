package ca.spottedleaf.dataconverter.minecraft.datatypes;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.MCVersionRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.util.Long2ObjectArraySortedMap;
import java.util.ArrayList;
import java.util.List;

public class MCDataType extends DataType<MapType, MapType> {
   public final String name;
   protected final ArrayList<DataConverter<MapType, MapType>> structureConverters = new ArrayList<>();
   protected final Long2ObjectArraySortedMap<List<DataWalker<MapType>>> structureWalkers = new Long2ObjectArraySortedMap<>();
   protected final Long2ObjectArraySortedMap<List<DataHook<MapType, MapType>>> structureHooks = new Long2ObjectArraySortedMap<>();

   public MCDataType(String name) {
      this.name = name;
   }

   public void addStructureConverter(DataConverter<MapType, MapType> converter) {
      MCVersionRegistry.checkVersion(converter.getEncodedVersion());
      boolean sort = !this.structureConverters.isEmpty() && DataConverter.LOWEST_VERSION_COMPARATOR.compare(this.structureConverters.getLast(), converter) > 0;
      this.structureConverters.add(converter);
      if (sort) {
         this.structureConverters.sort(DataConverter.LOWEST_VERSION_COMPARATOR);
      }
   }

   public void addStructureWalker(int minVersion, DataWalker<MapType> walker) {
      this.addStructureWalker(minVersion, 0, walker);
   }

   public void addStructureWalker(int minVersion, int versionStep, DataWalker<MapType> walker) {
      this.structureWalkers.computeIfAbsent(DataConverter.encodeVersions(minVersion, versionStep), keyInMap -> new ArrayList<>()).add(walker);
   }

   public void addStructureHook(int minVersion, DataHook<MapType, MapType> hook) {
      this.addStructureHook(minVersion, 0, hook);
   }

   public void addStructureHook(int minVersion, int versionStep, DataHook<MapType, MapType> hook) {
      this.structureHooks.computeIfAbsent(DataConverter.encodeVersions(minVersion, versionStep), keyInMap -> new ArrayList<>()).add(hook);
   }

   public MapType convert(MapType data, long fromVersion, long toVersion) {
      MapType ret = null;
      List<DataConverter<MapType, MapType>> converters = this.structureConverters;
      int i = 0;

      for (int len = converters.size(); i < len; i++) {
         DataConverter<MapType, MapType> converter = converters.get(i);
         long converterVersion = converter.getEncodedVersion();
         if (converterVersion > fromVersion) {
            if (converterVersion > toVersion) {
               break;
            }

            List<DataHook<MapType, MapType>> hooks = this.structureHooks.getFloor(converterVersion);
            if (hooks != null) {
               int k = 0;

               for (int klen = hooks.size(); k < klen; k++) {
                  MapType replace = hooks.get(k).preHook(data, fromVersion, toVersion);
                  if (replace != null) {
                     data = replace;
                     ret = replace;
                  }
               }
            }

            MapType replace = converter.convert(data, fromVersion, toVersion);
            if (replace != null) {
               data = replace;
               ret = replace;
            }

            hooks = this.structureHooks.getFloor(toVersion);
            if (hooks != null) {
               int klen = hooks.size();

               for (int k = klen - 1; k >= 0; k--) {
                  MapType postReplace = hooks.get(k).postHook(data, fromVersion, toVersion);
                  if (postReplace != null) {
                     data = postReplace;
                     ret = postReplace;
                  }
               }
            }
         }
      }

      List<DataHook<MapType, MapType>> hooks = this.structureHooks.getFloor(toVersion);
      if (hooks != null) {
         int k = 0;

         for (int klen = hooks.size(); k < klen; k++) {
            MapType replace = hooks.get(k).preHook(data, fromVersion, toVersion);
            if (replace != null) {
               data = replace;
               ret = replace;
            }
         }
      }

      List<DataWalker<MapType>> walkers = this.structureWalkers.getFloor(toVersion);
      if (walkers != null) {
         int ix = 0;

         for (int len = walkers.size(); ix < len; ix++) {
            MapType replace = walkers.get(ix).walk(data, fromVersion, toVersion);
            if (replace != null) {
               data = replace;
               ret = replace;
            }
         }
      }

      if (hooks != null) {
         int klen = hooks.size();

         for (int k = klen - 1; k >= 0; k--) {
            MapType postReplace = hooks.get(k).postHook(data, fromVersion, toVersion);
            if (postReplace != null) {
               data = postReplace;
               ret = postReplace;
            }
         }
      }

      return ret;
   }
}
