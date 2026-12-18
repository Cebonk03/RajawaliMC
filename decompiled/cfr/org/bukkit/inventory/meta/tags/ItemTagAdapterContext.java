/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta.tags;

import org.bukkit.inventory.meta.tags.CustomItemTagContainer;
import org.jetbrains.annotations.NotNull;

@Deprecated(since="1.14", forRemoval=true)
public interface ItemTagAdapterContext {
    @NotNull
    public CustomItemTagContainer newTagContainer();
}

