/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.entity;

import java.util.Collection;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface PlayerGiveResult {
    public @Unmodifiable Collection<ItemStack> leftovers();

    public @Unmodifiable Collection<Item> drops();
}

