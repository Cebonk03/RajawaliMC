/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.persistence;

import org.bukkit.persistence.PersistentDataContainer;
import org.jetbrains.annotations.NotNull;

public interface PersistentDataAdapterContext {
    @NotNull
    public PersistentDataContainer newPersistentDataContainer();
}

