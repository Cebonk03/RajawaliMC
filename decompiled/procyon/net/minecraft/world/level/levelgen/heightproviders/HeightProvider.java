// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Function;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;

public abstract class HeightProvider
{
    private static final Codec<Either<VerticalAnchor, HeightProvider>> CONSTANT_OR_DISPATCH_CODEC;
    public static final Codec<HeightProvider> CODEC;
    
    public abstract int sample(final RandomSource p0, final WorldGenerationContext p1);
    
    public abstract HeightProviderType<?> getType();
    
    static {
        CONSTANT_OR_DISPATCH_CODEC = Codec.either(VerticalAnchor.CODEC, BuiltInRegistries.HEIGHT_PROVIDER_TYPE.byNameCodec().dispatch((Function<? super HeightProvider, ? extends HeightProviderType<?>>)HeightProvider::getType, (Function<? super HeightProviderType<?>, ? extends MapCodec<? extends HeightProvider>>)HeightProviderType::codec));
        CODEC = HeightProvider.CONSTANT_OR_DISPATCH_CODEC.xmap(either -> either.map(ConstantHeight::of, heightProvider -> heightProvider), heightProvider -> (heightProvider.getType() == HeightProviderType.CONSTANT) ? Either.left(((ConstantHeight)heightProvider).getValue()) : Either.right(heightProvider));
    }
}
