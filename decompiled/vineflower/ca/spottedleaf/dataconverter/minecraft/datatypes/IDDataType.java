package ca.spottedleaf.dataconverter.minecraft.datatypes;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.util.Long2ObjectArraySortedMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IDDataType extends MCDataType {
   protected final Map<String, Long2ObjectArraySortedMap<List<DataWalker<MapType>>>> walkersById = new HashMap<>();

   public IDDataType(String name) {
      super(name);
   }

   public void addConverterForId(final String id, final DataConverter<MapType, MapType> converter) {
      this.addStructureConverter(new DataConverter<MapType, MapType>(converter.getToVersion(), converter.getVersionStep()) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            return !id.equals(data.getString("id")) ? null : converter.convert(data, sourceVersion, toVersion);
         }
      });
   }

   public boolean hasWalkers(String id) {
      return this.walkersById.containsKey(id);
   }

   public void addWalker(int minVersion, String id, DataWalker<MapType> walker) {
      this.addWalker(minVersion, 0, id, walker);
   }

   public void addWalker(int minVersion, int versionStep, String id, DataWalker<MapType> walker) {
      this.walkersById
         .computeIfAbsent(id, keyInMap -> new Long2ObjectArraySortedMap<>())
         .computeIfAbsent(DataConverter.encodeVersions(minVersion, versionStep), keyInMap -> new ArrayList<>())
         .add(walker);
   }

   public void copyWalkers(int minVersion, String fromId, String toId) {
      this.copyWalkers(minVersion, 0, fromId, toId);
   }

   public void copyWalkers(int minVersion, int versionStep, String fromId, String toId) {
      long version = DataConverter.encodeVersions(minVersion, versionStep);
      Long2ObjectArraySortedMap<List<DataWalker<MapType>>> walkersForId = this.walkersById.get(fromId);
      if (walkersForId != null) {
         List<DataWalker<MapType>> nearest = walkersForId.getFloor(version);
         if (nearest != null) {
            for (DataWalker<MapType> walker : nearest) {
               this.addWalker(minVersion, versionStep, toId, walker);
            }
         }
      }
   }

   @Override
   public MapType convert(MapType data, long fromVersion, long toVersion) {
      MapType ret = null;
      List<DataConverter<MapType, MapType>> converters = super.structureConverters;
      int i = 0;

      for (int len = converters.size(); i < len; i++) {
         DataConverter<MapType, MapType> converter = converters.get(i);
         long converterVersion = converter.getEncodedVersion();
         if (converterVersion > fromVersion) {
            if (converterVersion > toVersion) {
               break;
            }

            List<DataHook<MapType, MapType>> hooks = super.structureHooks.getFloor(converterVersion);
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

            hooks = super.structureHooks.getFloor(toVersion);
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

      List<DataHook<MapType, MapType>> hooks = super.structureHooks.getFloor(toVersion);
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

      List<DataWalker<MapType>> walkers = super.structureWalkers.getFloor(toVersion);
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

      Long2ObjectArraySortedMap<List<DataWalker<MapType>>> walkersByVersion = this.walkersById.get(data.getString("id"));
      if (walkersByVersion != null) {
         List<DataWalker<MapType>> walkersForId = walkersByVersion.getFloor(toVersion);
         if (walkersForId != null) {
            int ix = 0;

            for (int len = walkersForId.size(); ix < len; ix++) {
               MapType replace = walkersForId.get(ix).walk(data, fromVersion, toVersion);
               if (replace != null) {
                  data = replace;
                  ret = replace;
               }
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
