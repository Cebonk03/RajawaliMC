// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.score;

import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.level.storage.loot.LootContext;

public interface ScoreboardNameProvider
{
    ScoreHolder getScoreHolder(final LootContext p0);
    
    LootScoreProviderType getType();
    
    Set<ContextKey<?>> getReferencedContextParams();
}
