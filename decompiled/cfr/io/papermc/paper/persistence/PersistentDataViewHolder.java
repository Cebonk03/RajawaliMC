/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.persistence;

import io.papermc.paper.persistence.PersistentDataContainerView;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface PersistentDataViewHolder {
    public PersistentDataContainerView getPersistentDataContainer();
}

