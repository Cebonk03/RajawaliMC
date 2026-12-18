// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.score;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.MapCodec;

record FixedScoreboardNameProvider(String name) implements ScoreboardNameProvider {
    public static final MapCodec<FixedScoreboardNameProvider> CODEC;
    
    public static ScoreboardNameProvider forName(final String name) {
        return new FixedScoreboardNameProvider(name);
    }
    
    @Override
    public LootScoreProviderType getType() {
        return ScoreboardNameProviders.FIXED;
    }
    
    @Override
    public ScoreHolder getScoreHolder(final LootContext context) {
        return ScoreHolder.forNameOnly(this.name);
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of();
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("name").forGetter(FixedScoreboardNameProvider::name)).apply(instance, FixedScoreboardNameProvider::new));
    }
}
