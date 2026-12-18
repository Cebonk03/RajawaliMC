/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.hooks;

import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;

public class DataHookValueTypeEnforceNamespaced
implements DataHook<Object, Object> {
    private static transient /* synthetic */ String cgNiUzSmAH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public Object preHook(Object data, long fromVersion, long toVersion) {
        if (data instanceof String) {
            String string = (String)data;
            return NamespaceUtil.correctNamespaceOrNull(string);
        }
        return null;
    }

    @Override
    public Object postHook(Object data, long fromVersion, long toVersion) {
        return null;
    }
}

