// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.util;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

@Deprecated(since = "1.21", forRemoval = true)
@ApiStatus.Internal
@ApiStatus.ScheduledForRemoval(inVersion = "1.22")
public interface OldEnum<T extends OldEnum<T>> extends Comparable<T>
{
    @Deprecated(since = "1.21", forRemoval = true)
    @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
    int compareTo(@NotNull final T p0);
    
    @Deprecated(since = "1.21", forRemoval = true)
    @NotNull
    @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
    String name();
    
    @Deprecated(since = "1.21", forRemoval = true)
    @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
    int ordinal();
}
