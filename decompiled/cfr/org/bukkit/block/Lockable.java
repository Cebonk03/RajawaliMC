/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Lockable {
    public boolean isLocked();

    @Deprecated(since="1.21.2")
    @NotNull
    public String getLock();

    @Deprecated(since="1.21.2")
    public void setLock(@Nullable String var1);

    @ApiStatus.Experimental
    public void setLockItem(@Nullable ItemStack var1);
}

