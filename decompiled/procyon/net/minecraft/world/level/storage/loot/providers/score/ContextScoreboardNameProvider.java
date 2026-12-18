// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.score;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.scores.ScoreHolder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootContext;

record ContextScoreboardNameProvider(LootContext.EntityTarget target) implements ScoreboardNameProvider {
    public static final MapCodec<ContextScoreboardNameProvider> CODEC;
    public static final Codec<ContextScoreboardNameProvider> INLINE_CODEC;
    
    public static ScoreboardNameProvider forTarget(final LootContext.EntityTarget target) {
        return new ContextScoreboardNameProvider(target);
    }
    
    @Override
    public LootScoreProviderType getType() {
        return ScoreboardNameProviders.CONTEXT;
    }
    
    @Override
    public ScoreHolder getScoreHolder(final LootContext context) {
        return context.getOptionalParameter((ContextKey<ScoreHolder>)this.target.contextParam());
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Set.of(this.target.contextParam());
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LootContext.EntityTarget.CODEC.fieldOf("target").forGetter(ContextScoreboardNameProvider::target)).apply(instance, ContextScoreboardNameProvider::new));
        INLINE_CODEC = LootContext.EntityTarget.CODEC.xmap((Function<? super Object, ? extends ContextScoreboardNameProvider>)ContextScoreboardNameProvider::new, (Function<? super ContextScoreboardNameProvider, ?>)ContextScoreboardNameProvider::target);
    }
}
