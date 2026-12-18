// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.metadata;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

@Deprecated
public class FixedMetadataValue extends LazyMetadataValue
{
    private final Object internalValue;
    
    public FixedMetadataValue(@NotNull final Plugin owningPlugin, @Nullable final Object value) {
        super(owningPlugin);
        this.internalValue = value;
    }
    
    @Override
    public void invalidate() {
    }
    
    @Nullable
    @Override
    public Object value() {
        return this.internalValue;
    }
}
