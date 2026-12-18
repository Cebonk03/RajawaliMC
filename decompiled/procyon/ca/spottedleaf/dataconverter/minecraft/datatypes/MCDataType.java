// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.datatypes;

import java.util.Comparator;
import ca.spottedleaf.dataconverter.minecraft.MCVersionRegistry;
import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import java.util.List;
import ca.spottedleaf.dataconverter.util.Long2ObjectArraySortedMap;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import java.util.ArrayList;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;

public class MCDataType extends DataType<MapType, MapType>
{
    public final String name;
    protected final ArrayList<DataConverter<MapType, MapType>> structureConverters;
    protected final Long2ObjectArraySortedMap<List<DataWalker<MapType>>> structureWalkers;
    protected final Long2ObjectArraySortedMap<List<DataHook<MapType, MapType>>> structureHooks;
    
    public MCDataType(final String name) {
        this.structureConverters = new ArrayList<DataConverter<MapType, MapType>>();
        this.structureWalkers = new Long2ObjectArraySortedMap<List<DataWalker<MapType>>>();
        this.structureHooks = new Long2ObjectArraySortedMap<List<DataHook<MapType, MapType>>>();
        this.name = name;
    }
    
    public void addStructureConverter(final DataConverter<MapType, MapType> converter) {
        MCVersionRegistry.checkVersion(converter.getEncodedVersion());
        final boolean sort = !this.structureConverters.isEmpty() && DataConverter.LOWEST_VERSION_COMPARATOR.compare(this.structureConverters.getLast(), converter) > 0;
        this.structureConverters.add(converter);
        if (sort) {
            this.structureConverters.sort(DataConverter.LOWEST_VERSION_COMPARATOR);
        }
    }
    
    public void addStructureWalker(final int minVersion, final DataWalker<MapType> walker) {
        this.addStructureWalker(minVersion, 0, walker);
    }
    
    public void addStructureWalker(final int minVersion, final int versionStep, final DataWalker<MapType> walker) {
        this.structureWalkers.computeIfAbsent(DataConverter.encodeVersions(minVersion, versionStep), keyInMap -> new ArrayList()).add(walker);
    }
    
    public void addStructureHook(final int minVersion, final DataHook<MapType, MapType> hook) {
        this.addStructureHook(minVersion, 0, hook);
    }
    
    public void addStructureHook(final int minVersion, final int versionStep, final DataHook<MapType, MapType> hook) {
        this.structureHooks.computeIfAbsent(DataConverter.encodeVersions(minVersion, versionStep), keyInMap -> new ArrayList()).add(hook);
    }
    
    @Override
    public MapType convert(MapType data, final long fromVersion, final long toVersion) {
        MapType ret = null;
        final List<DataConverter<MapType, MapType>> converters = this.structureConverters;
        for (int i = 0, len = converters.size(); i < len; ++i) {
            final DataConverter<MapType, MapType> converter = converters.get(i);
            final long converterVersion = converter.getEncodedVersion();
            if (converterVersion > fromVersion) {
                if (converterVersion > toVersion) {
                    break;
                }
                List<DataHook<MapType, MapType>> hooks = this.structureHooks.getFloor(converterVersion);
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
                hooks = this.structureHooks.getFloor(toVersion);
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
        final List<DataHook<MapType, MapType>> hooks2 = this.structureHooks.getFloor(toVersion);
        if (hooks2 != null) {
            for (int l = 0, klen2 = hooks2.size(); l < klen2; ++l) {
                final MapType replace3 = hooks2.get(l).preHook(data, fromVersion, toVersion);
                if (replace3 != null) {
                    data = (ret = replace3);
                }
            }
        }
        final List<DataWalker<MapType>> walkers = this.structureWalkers.getFloor(toVersion);
        if (walkers != null) {
            for (int m = 0, len2 = walkers.size(); m < len2; ++m) {
                final MapType replace4 = walkers.get(m).walk(data, fromVersion, toVersion);
                if (replace4 != null) {
                    data = (ret = replace4);
                }
            }
        }
        if (hooks2 != null) {
            final int klen2 = hooks2.size();
            for (int k2 = klen2 - 1; k2 >= 0; --k2) {
                final MapType postReplace2 = hooks2.get(k2).postHook(data, fromVersion, toVersion);
                if (postReplace2 != null) {
                    data = (ret = postReplace2);
                }
            }
        }
        return ret;
    }
}
