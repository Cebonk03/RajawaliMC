// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.datafixers.kinds.App;
import java.util.function.Function;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

public class NumberProviders
{
    private static final Codec<NumberProvider> TYPED_CODEC;
    public static final Codec<NumberProvider> CODEC;
    public static final LootNumberProviderType CONSTANT;
    public static final LootNumberProviderType UNIFORM;
    public static final LootNumberProviderType BINOMIAL;
    public static final LootNumberProviderType SCORE;
    public static final LootNumberProviderType STORAGE;
    public static final LootNumberProviderType ENCHANTMENT_LEVEL;
    
    private static LootNumberProviderType register(final String name, final MapCodec<? extends NumberProvider> codec) {
        return Registry.register(BuiltInRegistries.LOOT_NUMBER_PROVIDER_TYPE, Identifier.withDefaultNamespace(name), new LootNumberProviderType(codec));
    }
    
    static {
        TYPED_CODEC = BuiltInRegistries.LOOT_NUMBER_PROVIDER_TYPE.byNameCodec().dispatch((Function<? super NumberProvider, ? extends LootNumberProviderType>)NumberProvider::getType, (Function<? super LootNumberProviderType, ? extends MapCodec<? extends NumberProvider>>)LootNumberProviderType::codec);
        CODEC = Codec.lazyInitialized(() -> {
            final Codec<NumberProvider> codec = Codec.withAlternative(NumberProviders.TYPED_CODEC, UniformGenerator.CODEC.codec());
            return Codec.either(ConstantValue.INLINE_CODEC, codec).xmap((Function<? super Either<ConstantValue, NumberProvider>, ?>)Either::unwrap, numberProvider -> {
                Either<ConstantValue, Object> either;
                if (numberProvider instanceof final ConstantValue constantValue) {
                    either = Either.left(constantValue);
                }
                else {
                    either = (Either<ConstantValue, Object>)Either.right(numberProvider);
                }
                return (Codec<Object>)either;
            });
        });
        CONSTANT = register("constant", ConstantValue.CODEC);
        UNIFORM = register("uniform", UniformGenerator.CODEC);
        BINOMIAL = register("binomial", BinomialDistributionGenerator.CODEC);
        SCORE = register("score", ScoreboardValue.CODEC);
        STORAGE = register("storage", StorageValue.CODEC);
        ENCHANTMENT_LEVEL = register("enchantment_level", EnchantmentLevelProvider.CODEC);
    }
}
