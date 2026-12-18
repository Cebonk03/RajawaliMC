/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.persistence;

import io.papermc.paper.persistence.PersistentDataViewHolder;
import org.bukkit.persistence.PersistentDataContainer;
import org.jetbrains.annotations.NotNull;

public interface PersistentDataHolder
extends PersistentDataViewHolder {
    @Override
    @NotNull
    public PersistentDataContainer getPersistentDataContainer();
}

