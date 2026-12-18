// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.advancement;

import java.util.Collection;
import org.jetbrains.annotations.Nullable;
import java.util.Date;
import org.jetbrains.annotations.NotNull;

public interface AdvancementProgress
{
    @NotNull
    Advancement getAdvancement();
    
    boolean isDone();
    
    boolean awardCriteria(@NotNull final String p0);
    
    boolean revokeCriteria(@NotNull final String p0);
    
    @Nullable
    Date getDateAwarded(@NotNull final String p0);
    
    @NotNull
    Collection<String> getRemainingCriteria();
    
    @NotNull
    Collection<String> getAwardedCriteria();
}
