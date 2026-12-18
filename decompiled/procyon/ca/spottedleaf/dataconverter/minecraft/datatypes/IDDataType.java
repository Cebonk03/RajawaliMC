// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.datatypes;

import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;
import java.util.Iterator;
import java.util.ArrayList;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import java.util.HashMap;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import java.util.List;
import ca.spottedleaf.dataconverter.util.Long2ObjectArraySortedMap;
import java.util.Map;

public class IDDataType extends MCDataType
{
    protected final Map<String, Long2ObjectArraySortedMap<List<DataWalker<MapType>>>> walkersById;
    
    public IDDataType(final String name) {
        super(name);
        this.walkersById = new HashMap<String, Long2ObjectArraySortedMap<List<DataWalker<MapType>>>>();
    }
    
    public void addConverterForId(final String id, final DataConverter<MapType, MapType> converter) {
        this.addStructureConverter(new DataConverter<MapType, MapType>(this, converter.getToVersion(), converter.getVersionStep()) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                if (!id.equals(data.getString("id"))) {
                    return null;
                }
                return converter.convert(data, sourceVersion, toVersion);
            }
        });
    }
    
    public boolean hasWalkers(final String id) {
        return this.walkersById.containsKey(id);
    }
    
    public void addWalker(final int minVersion, final String id, final DataWalker<MapType> walker) {
        this.addWalker(minVersion, 0, id, walker);
    }
    
    public void addWalker(final int minVersion, final int versionStep, final String id, final DataWalker<MapType> walker) {
        this.walkersById.computeIfAbsent(id, keyInMap -> new Long2ObjectArraySortedMap()).computeIfAbsent(DataConverter.encodeVersions(minVersion, versionStep), keyInMap -> new ArrayList()).add(walker);
    }
    
    public void copyWalkers(final int minVersion, final String fromId, final String toId) {
        this.copyWalkers(minVersion, 0, fromId, toId);
    }
    
    public void copyWalkers(final int minVersion, final int versionStep, final String fromId, final String toId) {
        final long version = DataConverter.encodeVersions(minVersion, versionStep);
        final Long2ObjectArraySortedMap<List<DataWalker<MapType>>> walkersForId = this.walkersById.get(fromId);
        if (walkersForId == null) {
            return;
        }
        final List<DataWalker<MapType>> nearest = walkersForId.getFloor(version);
        if (nearest == null) {
            return;
        }
        for (final DataWalker<MapType> walker : nearest) {
            this.addWalker(minVersion, versionStep, toId, walker);
        }
    }
    
    @Override
    public MapType convert(MapType data, final long fromVersion, final long toVersion) {
        MapType ret = null;
        final List<DataConverter<MapType, MapType>> converters = super.structureConverters;
        for (int i = 0, len = converters.size(); i < len; ++i) {
            final DataConverter<MapType, MapType> converter = converters.get(i);
            final long converterVersion = converter.getEncodedVersion();
            if (converterVersion > fromVersion) {
                if (converterVersion > toVersion) {
                    break;
                }
                List<DataHook<MapType, MapType>> hooks = super.structureHooks.getFloor(converterVersion);
                if (hooks != null) {
                    for (int k = 0, klen = hooks.size(); k < klen; ++k) {
                        final MapType replace = hooks.get(k).preHook(data, fromVersion, toVersion);
                        if (replace != null) {
                            data = (ret = replace);
                        }
                    }
                }
                final MapType replace2 = converter.convert(data, fromVersion, toVersion);
                if (replace2 != null) {
                    data = (ret = replace2);
                }
                hooks = super.structureHooks.getFloor(toVersion);
                if (hooks != null) {
                    final int klen = hooks.size();
                    for (int j = klen - 1; j >= 0; --j) {
                        final MapType postReplace = hooks.get(j).postHook(data, fromVersion, toVersion);
                        if (postReplace != null) {
                            data = (ret = postReplace);
                        }
                    }
                }
            }
        }
        final List<DataHook<MapType, MapType>> hooks2 = super.structureHooks.getFloor(toVersion);
        if (hooks2 != null) {
            for (int l = 0, klen2 = hooks2.size(); l < klen2; ++l) {
                final MapType replace3 = hooks2.get(l).preHook(data, fromVersion, toVersion);
                if (replace3 != null) {
                    data = (ret = replace3);
                }
            }
        }
        final List<DataWalker<MapType>> walkers = super.structureWalkers.getFloor(toVersion);
        if (walkers != null) {
            for (int m = 0, len2 = walkers.size(); m < len2; ++m) {
                final MapType replace4 = walkers.get(m).walk(data, fromVersion, toVersion);
                if (replace4 != null) {
                    data = (ret = replace4);
                }
            }
        }
        final Long2ObjectArraySortedMap<List<DataWalker<MapType>>> walkersByVersion = this.walkersById.get(data.getString("id"));
        if (walkersByVersion != null) {
            final List<DataWalker<MapType>> walkersForId = walkersByVersion.getFloor(toVersion);
            if (walkersForId != null) {
                for (int i2 = 0, len3 = walkersForId.size(); i2 < len3; ++i2) {
                    final MapType replace2 = walkersForId.get(i2).walk(data, fromVersion, toVersion);
                    if (replace2 != null) {
                        data = (ret = replace2);
                    }
                }
            }
        }
        if (hooks2 != null) {
            final int klen3 = hooks2.size();
            for (int k2 = klen3 - 1; k2 >= 0; --k2) {
                final MapType postReplace2 = hooks2.get(k2).postHook(data, fromVersion, toVersion);
                if (postReplace2 != null) {
                    data = (ret = postReplace2);
                }
            }
        }
        return ret;
    }
}
