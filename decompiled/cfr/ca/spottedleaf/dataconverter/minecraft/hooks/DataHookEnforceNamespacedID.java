/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.hooks;

import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;

public class DataHookEnforceNamespacedID
implements DataHook<MapType, MapType> {
    private final String path;
    private static transient /* synthetic */ String jOLERHJfxr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DataHookEnforceNamespacedID() {
        this("id");
    }

    public DataHookEnforceNamespacedID(String path) {
        this.path = path;
    }

    @Override
    public MapType preHook(MapType data, long fromVersion, long toVersion) {
        NamespaceUtil.enforceForPath(data, this.path);
        return null;
    }

    @Override
    public MapType postHook(MapType data, long fromVersion, long toVersion) {
        return null;
    }
}

