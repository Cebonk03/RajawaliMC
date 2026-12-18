/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.util;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@Deprecated(since="1.21", forRemoval=true)
@ApiStatus.Internal
@ApiStatus.ScheduledForRemoval(inVersion="1.22")
public interface OldEnum<T extends OldEnum<T>>
extends Comparable<T> {
    @Override
    @Deprecated(since="1.21", forRemoval=true)
    @ApiStatus.ScheduledForRemoval(inVersion="1.22")
    public int compareTo(@NotNull T var1);

    @Deprecated(since="1.21", forRemoval=true)
    @NotNull
    @ApiStatus.ScheduledForRemoval(inVersion="1.22")
    public String name();

    @Deprecated(since="1.21", forRemoval=true)
    @ApiStatus.ScheduledForRemoval(inVersion="1.22")
    public int ordinal();
}

