// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.scheduler;

import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

public interface BukkitTask
{
    int getTaskId();
    
    @NotNull
    Plugin getOwner();
    
    boolean isSync();
    
    boolean isCancelled();
    
    void cancel();
}
