/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier.argument.resolvers.selector;

import io.papermc.paper.command.brigadier.argument.resolvers.selector.SelectorArgumentResolver;
import java.util.List;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface EntitySelectorArgumentResolver
extends SelectorArgumentResolver<List<Entity>> {
}

