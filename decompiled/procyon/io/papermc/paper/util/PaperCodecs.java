// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import org.bukkit.Registry;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import com.mojang.datafixers.util.Pair;
import io.papermc.paper.adventure.AdventureCodecs;
import io.papermc.paper.registry.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import org.bukkit.Keyed;
import io.papermc.paper.registry.RegistryKey;
import net.minecraft.core.Holder;
import java.util.function.Function;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.OptionalFieldCodec;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.kyori.adventure.util.TriState;
import com.mojang.serialization.Codec;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class PaperCodecs
{
    public static final Codec<TriState> TRI_STATE_CODEC;
    
    public static <M> MapCodec<Optional<M>> lenientCodec(final String name, final Codec<M> codec) {
        return (MapCodec<Optional<M>>)new OptionalFieldCodec<M>(name, codec, true) {
            @Override
            public <T> RecordBuilder<T> encode(final Optional<M> input, final DynamicOps<T> ops, final RecordBuilder<T> prefix) {
                if (input.isPresent()) {
                    final DataResult<T> result = codec.encodeStart(ops, input.get());
                    if (!result.isError()) {
                        return prefix.add(name, result);
                    }
                }
                return prefix;
            }
        };
    }
    
    public static <A extends Keyed, M> Decoder<A> registryFileDecoderFor(final Decoder<? extends M> directNmsDecoder, final Function<? super Holder<M>, A> directHolderConverter, final RegistryKey<A> registryKey, final boolean allowInline) {
        final Decoder.Terminal<A> terminalDecoder = directNmsDecoder.map(nms -> directHolderConverter.apply(Holder.direct(nms))).terminal();
        return Decoder.ofTerminal((Decoder.Terminal<? extends A>)new Decoder.Terminal<A>() {
            @Override
            public <T> DataResult<A> decode(final DynamicOps<T> ops, final T input) {
                if (!(ops instanceof RegistryOps)) {
                    return terminalDecoder.decode(ops, input);
                }
                final Registry<A> registry = RegistryAccess.registryAccess().getRegistry(registryKey);
                final DataResult<Pair<Key, T>> keyDataResult = AdventureCodecs.KEY_CODEC.decode(ops, input);
                if (keyDataResult.result().isEmpty()) {
                    return allowInline ? terminalDecoder.decode(ops, input) : DataResult.error(() -> "Inline definitions not allowed here");
                }
                final Pair<Key, T> pair = keyDataResult.result().get();
                final TypedKey<A> elementKey = TypedKey.create(registryKey, pair.getFirst());
                final A value = registry.get(elementKey);
                if (value == null) {
                    return DataResult.error(() -> "Failed to get element " + String.valueOf(elementKey));
                }
                return DataResult.success(value);
            }
        });
    }
    
    private PaperCodecs() {
    }
    
    static {
        TRI_STATE_CODEC = Codec.STRING.comapFlatMap(name -> {
            try {
                return DataResult.success(TriState.valueOf(name));
            }
            catch (final IllegalArgumentException e) {
                return DataResult.error(() -> "Unknown TriState value: " + name);
            }
        }, (Function<? super TriState, ?>)Enum::name);
    }
}
