// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.hooks;

import ca.spottedleaf.dataconverter.util.NamespaceUtil;
import ca.spottedleaf.dataconverter.converters.datatypes.DataHook;

public class DataHookValueTypeEnforceNamespaced implements DataHook<Object, Object>
{
    @Override
    public Object preHook(final Object data, final long fromVersion, final long toVersion) {
        if (data instanceof final String string) {
            return NamespaceUtil.correctNamespaceOrNull(string);
        }
        return null;
    }
    
    @Override
    public Object postHook(final Object data, final long fromVersion, final long toVersion) {
        return null;
    }
}
