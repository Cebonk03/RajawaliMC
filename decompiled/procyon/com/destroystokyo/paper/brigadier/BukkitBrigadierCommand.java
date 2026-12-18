// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.brigadier;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.function.Predicate;
import com.mojang.brigadier.Command;

@Deprecated(forRemoval = true, since = "1.20.6")
public interface BukkitBrigadierCommand<S extends BukkitBrigadierCommandSource> extends Command<S>, Predicate<S>, SuggestionProvider<S>
{
}
