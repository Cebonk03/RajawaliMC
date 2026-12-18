// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.nbt;

import com.mojang.datafixers.kinds.App;
import java.util.function.Function;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

public class NbtProviders
{
    private static final Codec<NbtProvider> TYPED_CODEC;
    public static final Codec<NbtProvider> CODEC;
    public static final LootNbtProviderType STORAGE;
    public static final LootNbtProviderType CONTEXT;
    
    private static LootNbtProviderType register(final String name, final MapCodec<? extends NbtProvider> codec) {
        return Registry.register(BuiltInRegistries.LOOT_NBT_PROVIDER_TYPE, Identifier.withDefaultNamespace(name), new LootNbtProviderType(codec));
    }
    
    static {
        TYPED_CODEC = BuiltInRegistries.LOOT_NBT_PROVIDER_TYPE.byNameCodec().dispatch((Function<? super NbtProvider, ? extends LootNbtProviderType>)NbtProvider::getType, (Function<? super LootNbtProviderType, ? extends MapCodec<? extends NbtProvider>>)LootNbtProviderType::codec);
        CODEC = Codec.lazyInitialized(() -> Codec.either(ContextNbtProvider.INLINE_CODEC, NbtProviders.TYPED_CODEC).xmap((Function<? super Either<ContextNbtProvider, NbtProvider>, ?>)Either::unwrap, nbtProvider -> {
            App<Either.Mu<R>, L> app;
            if (nbtProvider instanceof final ContextNbtProvider contextNbtProvider) {
                app = (App<Either.Mu<R>, L>)Either.left(contextNbtProvider);
            }
            else {
                app = (App<Either.Mu<R>, L>)Either.right(nbtProvider);
            }
            return app;
        }));
        STORAGE = register("storage", StorageNbtProvider.CODEC);
        CONTEXT = register("context", ContextNbtProvider.MAP_CODEC);
    }
}
