// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface Lockable
{
    boolean isLocked();
    
    @Deprecated(since = "1.21.2")
    @NotNull
    String getLock();
    
    @Deprecated(since = "1.21.2")
    void setLock(@Nullable final String p0);
    
    @ApiStatus.Experimental
    void setLockItem(@Nullable final ItemStack p0);
}
