/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.brigadier;

import com.destroystokyo.paper.brigadier.BukkitBrigadierCommandSource;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.function.Predicate;

@Deprecated(forRemoval=true, since="1.20.6")
public interface BukkitBrigadierCommand<S extends BukkitBrigadierCommandSource>
extends Command<S>,
Predicate<S>,
SuggestionProvider<S> {
}

