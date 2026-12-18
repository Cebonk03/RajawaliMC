// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.Component;

public interface Nameable
{
    Component customName();
    
    void customName(final Component p0);
    
    @Deprecated
    @Nullable
    String getCustomName();
    
    @Deprecated
    void setCustomName(@Nullable final String p0);
}
