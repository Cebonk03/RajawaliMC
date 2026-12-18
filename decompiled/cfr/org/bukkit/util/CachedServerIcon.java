/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.util;

import org.jetbrains.annotations.Nullable;

public interface CachedServerIcon {
    @Nullable
    public String getData();

    default public boolean isEmpty() {
        return this.getData() == null;
    }
}

