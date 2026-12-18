/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.walkers.generic;

import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.types.MapType;

public class DataWalkerTypePaths<T, R>
implements DataWalker<MapType> {
    protected final DataType<T, R> type;
    protected final String[] paths;
    private static transient /* synthetic */ String SmELMFuUSM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DataWalkerTypePaths(DataType<T, R> type, String ... paths) {
        this.type = type;
        this.paths = paths;
    }

    @Override
    public final MapType walk(MapType data, long fromVersion, long toVersion) {
        for (String path : this.paths) {
            R converted;
            Object current = data.getGeneric(path);
            if (current == null || (converted = this.type.convert(current, fromVersion, toVersion)) == null) continue;
            data.setGeneric(path, converted);
        }
        return null;
    }
}

