// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.attribute;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface Attributable
{
    @Nullable
    AttributeInstance getAttribute(@NotNull final Attribute p0);
    
    void registerAttribute(@NotNull final Attribute p0);
}
