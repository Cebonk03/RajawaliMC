/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.persistence;

import java.util.List;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

public interface ListPersistentDataType<P, C>
extends PersistentDataType<List<P>, List<C>> {
    @NotNull
    public PersistentDataType<P, C> elementType();
}

