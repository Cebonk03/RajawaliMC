/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier.argument.predicate;

import java.util.function.Predicate;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface ItemStackPredicate
extends Predicate<ItemStack> {
}

