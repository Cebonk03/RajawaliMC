// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.storage.loot.providers.score.ScoreboardNameProviders;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.level.storage.loot.providers.score.ContextScoreboardNameProvider;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.providers.score.ScoreboardNameProvider;

record ScoreboardValue(ScoreboardNameProvider target, String score, float scale) implements NumberProvider {
    public static final MapCodec<ScoreboardValue> CODEC;
    
    @Override
    public LootNumberProviderType getType() {
        return NumberProviders.SCORE;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return this.target.getReferencedContextParams();
    }
    
    public static ScoreboardValue fromScoreboard(final LootContext.EntityTarget entityTarget, final String score) {
        return fromScoreboard(entityTarget, score, 1.0f);
    }
    
    public static ScoreboardValue fromScoreboard(final LootContext.EntityTarget entityTarget, final String score, final float scale) {
        return new ScoreboardValue(ContextScoreboardNameProvider.forTarget(entityTarget), score, scale);
    }
    
    @Override
    public float getFloat(final LootContext lootContext) {
        final ScoreHolder scoreHolder = this.target.getScoreHolder(lootContext);
        if (scoreHolder == null) {
            return 0.0f;
        }
        final Scoreboard scoreboard = lootContext.getLevel().getScoreboard();
        final Objective objective = scoreboard.getObjective(this.score);
        if (objective == null) {
            return 0.0f;
        }
        final ReadOnlyScoreInfo playerScoreInfo = scoreboard.getPlayerScoreInfo(scoreHolder, objective);
        return (playerScoreInfo == null) ? 0.0f : (playerScoreInfo.value() * this.scale);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ScoreboardNameProviders.CODEC.fieldOf("target").forGetter(ScoreboardValue::target), Codec.STRING.fieldOf("score").forGetter(ScoreboardValue::score), Codec.FLOAT.fieldOf("scale").orElse(1.0f).forGetter(ScoreboardValue::scale)).apply(instance, ScoreboardValue::new));
    }
}
