// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.score;

import com.mojang.datafixers.kinds.App;
import java.util.function.Function;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

public class ScoreboardNameProviders
{
    private static final Codec<ScoreboardNameProvider> TYPED_CODEC;
    public static final Codec<ScoreboardNameProvider> CODEC;
    public static final LootScoreProviderType FIXED;
    public static final LootScoreProviderType CONTEXT;
    
    private static LootScoreProviderType register(final String name, final MapCodec<? extends ScoreboardNameProvider> codec) {
        return Registry.register(BuiltInRegistries.LOOT_SCORE_PROVIDER_TYPE, Identifier.withDefaultNamespace(name), new LootScoreProviderType(codec));
    }
    
    static {
        TYPED_CODEC = BuiltInRegistries.LOOT_SCORE_PROVIDER_TYPE.byNameCodec().dispatch((Function<? super ScoreboardNameProvider, ? extends LootScoreProviderType>)ScoreboardNameProvider::getType, (Function<? super LootScoreProviderType, ? extends MapCodec<? extends ScoreboardNameProvider>>)LootScoreProviderType::codec);
        CODEC = Codec.lazyInitialized(() -> Codec.either(ContextScoreboardNameProvider.INLINE_CODEC, ScoreboardNameProviders.TYPED_CODEC).xmap((Function<? super Either<ContextScoreboardNameProvider, ScoreboardNameProvider>, ?>)Either::unwrap, scoreboardNameProvider -> {
            App<Either.Mu<R>, L> app;
            if (scoreboardNameProvider instanceof final ContextScoreboardNameProvider contextScoreboardNameProvider) {
                app = (App<Either.Mu<R>, L>)Either.left(contextScoreboardNameProvider);
            }
            else {
                app = (App<Either.Mu<R>, L>)Either.right(scoreboardNameProvider);
            }
            return app;
        }));
        FIXED = register("fixed", FixedScoreboardNameProvider.CODEC);
        CONTEXT = register("context", ContextScoreboardNameProvider.CODEC);
    }
}
