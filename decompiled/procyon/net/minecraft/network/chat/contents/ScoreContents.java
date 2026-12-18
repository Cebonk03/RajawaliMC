// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.network.chat.MutableComponent;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.entity.Entity;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.commands.arguments.selector.SelectorPattern;
import com.mojang.datafixers.util.Either;
import net.minecraft.network.chat.ComponentContents;

record ScoreContents(Either<SelectorPattern, String> name, String objective) implements ComponentContents {
    public static final MapCodec<ScoreContents> INNER_CODEC;
    public static final MapCodec<ScoreContents> MAP_CODEC;
    
    @Override
    public MapCodec<ScoreContents> codec() {
        return ScoreContents.MAP_CODEC;
    }
    
    private ScoreHolder findTargetName(final CommandSourceStack source) throws CommandSyntaxException {
        final Optional<SelectorPattern> optional = this.name.left();
        if (!optional.isPresent()) {
            return ScoreHolder.forNameOnly(this.name.right().orElseThrow());
        }
        final List<? extends Entity> list = optional.get().resolved().findEntities(source);
        if (list.isEmpty()) {
            return ScoreHolder.forNameOnly(optional.get().pattern());
        }
        if (list.size() != 1) {
            throw EntityArgument.ERROR_NOT_SINGLE_ENTITY.create();
        }
        return (ScoreHolder)list.getFirst();
    }
    
    private MutableComponent getScore(final ScoreHolder scoreHolder, final CommandSourceStack source) {
        final MinecraftServer server = source.getServer();
        if (server != null) {
            final Scoreboard scoreboard = server.getScoreboard();
            final Objective objective = scoreboard.getObjective(this.objective);
            if (objective != null) {
                final ReadOnlyScoreInfo playerScoreInfo = scoreboard.getPlayerScoreInfo(scoreHolder, objective);
                if (playerScoreInfo != null) {
                    return playerScoreInfo.formatValue(objective.numberFormatOrDefault(StyledFormat.NO_STYLE));
                }
            }
        }
        return Component.empty();
    }
    
    @Override
    public MutableComponent resolve(final CommandSourceStack source, final Entity entity, final int recursionDepth) throws CommandSyntaxException {
        if (source == null) {
            return Component.empty();
        }
        final ScoreHolder scoreHolder = this.findTargetName(source);
        final ScoreHolder scoreHolder2 = (entity != null && scoreHolder.equals(ScoreHolder.WILDCARD)) ? entity : scoreHolder;
        return this.getScore(scoreHolder2, source);
    }
    
    @Override
    public String toString() {
        return "score{name='" + String.valueOf(this.name) + "', objective='" + this.objective + "'}";
    }
    
    static {
        INNER_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.either(SelectorPattern.CODEC, Codec.STRING).fieldOf("name").forGetter(ScoreContents::name), Codec.STRING.fieldOf("objective").forGetter(ScoreContents::objective)).apply(instance, ScoreContents::new));
        MAP_CODEC = ScoreContents.INNER_CODEC.fieldOf("score");
    }
}
