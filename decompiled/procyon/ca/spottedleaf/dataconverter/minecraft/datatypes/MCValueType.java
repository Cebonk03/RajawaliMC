// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.datatypes;

import java.util.Comparator;
import ca.spottedleaf.dataconverter.minecraft.MCVersionRegistry;
import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;
import java.util.List;
import ca.spottedleaf.dataconverter.util.Long2ObjectArraySortedMap;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import java.util.ArrayList;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;

public class MCValueType extends DataType<Object, Object>
{
    public final String name;
    protected final ArrayList<DataConverter<Object, Object>> converters;
    protected final Long2ObjectArraySortedMap<List<DataHook<Object, Object>>> structureHooks;
    
    public MCValueType(final String name) {
        this.converters = new ArrayList<DataConverter<Object, Object>>();
        this.structureHooks = new Long2ObjectArraySortedMap<List<DataHook<Object, Object>>>();
        this.name = name;
    }
    
    public void addStructureHook(final int minVersion, final DataHook<Object, Object> hook) {
        this.addStructureHook(minVersion, 0, hook);
    }
    
    public void addStructureHook(final int minVersion, final int versionStep, final DataHook<Object, Object> hook) {
        this.structureHooks.computeIfAbsent(DataConverter.encodeVersions(minVersion, versionStep), keyInMap -> new ArrayList()).add(hook);
    }
    
    public void addConverter(final DataConverter<Object, Object> converter) {
        MCVersionRegistry.checkVersion(converter.getEncodedVersion());
        final boolean sort = !this.converters.isEmpty() && DataConverter.LOWEST_VERSION_COMPARATOR.compare(this.converters.getLast(), converter) > 0;
        this.converters.add(converter);
        if (sort) {
            this.converters.sort(DataConverter.LOWEST_VERSION_COMPARATOR);
        }
    }
    
    @Override
    public Object convert(final Object data, final long fromVersion, final long toVersion) {
        Object ret = null;
        final List<DataConverter<Object, Object>> converters = this.converters;
        for (int i = 0, len = converters.size(); i < len; ++i) {
            final DataConverter<Object, Object> converter = converters.get(i);
            final long converterVersion = converter.getEncodedVersion();
            if (converterVersion > fromVersion) {
                if (converterVersion > toVersion) {
                    break;
                }
                List<DataHook<Object, Object>> hooks = this.structureHooks.getFloor(converterVersion);
                if (hooks != null) {
                    for (int k = 0, klen = hooks.size(); k < klen; ++k) {
                        final Object replace = hooks.get(k).preHook((ret == null) ? data : ret, fromVersion, toVersion);
                        if (replace != null) {
                            ret = replace;
                        }
                    }
                }
                final Object converted = converter.convert((ret == null) ? data : ret, fromVersion, toVersion);
                if (converted != null) {
                    ret = converted;
                }
                hooks = this.structureHooks.getFloor(toVersion);
                if (hooks != null) {
                    for (int j = 0, klen2 = hooks.size(); j < klen2; ++j) {
                        final Object replace2 = hooks.get(j).postHook((ret == null) ? data : ret, fromVersion, toVersion);
                        if (replace2 != null) {
                            ret = replace2;
                        }
                    }
                }
            }
        }
        return ret;
    }
}
