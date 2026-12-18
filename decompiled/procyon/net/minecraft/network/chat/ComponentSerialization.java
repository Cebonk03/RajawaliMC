// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import java.util.stream.Stream;
import com.mojang.serialization.RecordBuilder;
import java.util.Iterator;
import com.mojang.serialization.MapDecoder;
import com.mojang.serialization.MapLike;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.contents.ObjectContents;
import net.minecraft.network.chat.contents.NbtContents;
import net.minecraft.network.chat.contents.SelectorContents;
import net.minecraft.network.chat.contents.ScoreContents;
import net.minecraft.network.chat.contents.KeybindContents;
import net.minecraft.network.chat.contents.PlainTextContents;
import com.mojang.datafixers.util.Either;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.network.chat.contents.TranslatableContents;
import io.papermc.paper.adventure.AdventureComponent;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import javax.annotation.Nullable;
import com.mojang.serialization.MapEncoder;
import java.util.Collection;
import java.util.function.Function;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.ExtraCodecs;
import java.util.List;
import com.mojang.serialization.JsonOps;
import net.minecraft.util.GsonHelper;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import io.netty.handler.codec.EncoderException;
import net.minecraft.resources.RegistryOps;
import io.netty.handler.codec.DecoderException;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtAccounter;
import java.util.function.Supplier;
import java.util.Locale;
import java.util.Map;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

public class ComponentSerialization
{
    public static final Codec<Component> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Component> STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Optional<Component>> OPTIONAL_STREAM_CODEC;
    public static final ThreadLocal<Boolean> DONT_RENDER_TRANSLATABLES;
    public static final StreamCodec<RegistryFriendlyByteBuf, Component> TRUSTED_STREAM_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Optional<Component>> TRUSTED_OPTIONAL_STREAM_CODEC;
    public static final StreamCodec<ByteBuf, Component> TRUSTED_CONTEXT_FREE_STREAM_CODEC;
    private static final Map<Locale, Codec<Component>> LOCALIZED_CODECS;
    
    private static StreamCodec<RegistryFriendlyByteBuf, Component> createTranslationAware(final Supplier<NbtAccounter> sizeTracker) {
        return new StreamCodec<RegistryFriendlyByteBuf, Component>() {
            final StreamCodec<ByteBuf, Tag> streamCodec = ByteBufCodecs.tagCodec(sizeTracker);
            
            @Override
            public Component decode(final RegistryFriendlyByteBuf registryFriendlyByteBuf) {
                final Tag tag = this.streamCodec.decode(registryFriendlyByteBuf);
                final RegistryOps<Tag> registryOps = registryFriendlyByteBuf.registryAccess().createSerializationContext((DynamicOps<Tag>)NbtOps.INSTANCE);
                return ComponentSerialization.CODEC.parse(registryOps, tag).getOrThrow(error -> new DecoderException("Failed to decode: " + error + " " + String.valueOf(tag)));
            }
            
            @Override
            public void encode(final RegistryFriendlyByteBuf registryFriendlyByteBuf, final Component object) {
                final RegistryOps<Tag> registryOps = registryFriendlyByteBuf.registryAccess().createSerializationContext((DynamicOps<Tag>)NbtOps.INSTANCE);
                final Tag tag = (ComponentSerialization.DONT_RENDER_TRANSLATABLES.get() ? ComponentSerialization.CODEC : ComponentSerialization.localizedCodec(registryFriendlyByteBuf.adventure$locale)).encodeStart(registryOps, object).getOrThrow(error -> new EncoderException("Failed to encode: " + error + " " + String.valueOf(object)));
                this.streamCodec.encode(registryFriendlyByteBuf, tag);
            }
        };
    }
    
    public static Codec<Component> flatRestrictedCodec(final int maxSize) {
        return new Codec<Component>() {
            @Override
            public <T> DataResult<Pair<Component, T>> decode(final DynamicOps<T> ops, final T input) {
                return ComponentSerialization.CODEC.decode(ops, input).flatMap(pair -> {
                    final Object val$maxSize = maxSize;
                    return this.isTooLarge((DynamicOps<Object>)ops, pair.getFirst()) ? DataResult.error(() -> "Component was too large: greater than max size " + maxSize) : DataResult.success(pair);
                });
            }
            
            @Override
            public <T> DataResult<T> encode(final Component input, final DynamicOps<T> ops, final T value) {
                return ComponentSerialization.CODEC.encodeStart(ops, input);
            }
            
            private <T> boolean isTooLarge(final DynamicOps<T> ops, final Component component) {
                final DataResult<JsonElement> dataResult = ComponentSerialization.CODEC.encodeStart(asJsonOps(ops), component);
                return dataResult.isSuccess() && GsonHelper.encodesLongerThan(dataResult.getOrThrow(), maxSize);
            }
            
            private static <T> DynamicOps<JsonElement> asJsonOps(final DynamicOps<T> ops) {
                Object o;
                if (ops instanceof final RegistryOps registryOps2) {
                    final RegistryOps<T> registryOps = registryOps2;
                    o = registryOps.withParent((DynamicOps<Object>)JsonOps.INSTANCE);
                }
                else {
                    o = JsonOps.INSTANCE;
                }
                return (DynamicOps<JsonElement>)o;
            }
        };
    }
    
    private static MutableComponent createFromList(final List<Component> components) {
        final MutableComponent mutableComponent = components.get(0).copy();
        for (int i = 1; i < components.size(); ++i) {
            mutableComponent.append(components.get(i));
        }
        return mutableComponent;
    }
    
    public static <T> MapCodec<T> createLegacyComponentMatcher(final ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends T>> idMapper, final Function<T, MapCodec<? extends T>> codecGetter, final String typeFieldName) {
        final MapCodec<T> mapCodec = new FuzzyCodec<T>(idMapper.values(), codecGetter);
        final MapCodec<T> mapCodec3;
        final MapCodec<T> mapCodec2 = idMapper.codec(Codec.STRING).dispatchMap(typeFieldName, (Function<? super T, ? extends MapCodec<? extends T>>)codecGetter, mapCodec3 -> mapCodec3);
        mapCodec3 = new StrictEither<T>(typeFieldName, mapCodec2, mapCodec);
        return ExtraCodecs.orCompressed(mapCodec3, mapCodec2);
    }
    
    public static Codec<Component> localizedCodec(final Locale locale) {
        if (locale == null) {
            return ComponentSerialization.CODEC;
        }
        return ComponentSerialization.LOCALIZED_CODECS.computeIfAbsent(locale, loc -> Codec.recursive("Component", selfCodec -> createCodec(selfCodec, loc)));
    }
    
    private static Codec<Component> createCodec(final Codec<Component> codec) {
        return createCodec(codec, null);
    }
    
    private static Codec<Component> createCodec(final Codec<Component> codec, @Nullable final Locale locale) {
        final ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends ComponentContents>> lateBoundIdMapper = new ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends ComponentContents>>();
        bootstrap(lateBoundIdMapper);
        final MapCodec<ComponentContents> mapCodec = createLegacyComponentMatcher(lateBoundIdMapper, ComponentContents::codec, "type");
        final Codec<Component> origCodec;
        Codec<Component> codec2 = origCodec = RecordCodecBuilder.create(instance -> instance.group(mapCodec.forGetter(Component::getContents), ExtraCodecs.nonEmptyList(codec.listOf()).optionalFieldOf("extra", List.of()).forGetter(Component::getSiblings), Style.Serializer.MAP_CODEC.forGetter(Component::getStyle)).apply(instance, MutableComponent::new));
        codec2 = new Codec<Component>() {
            @Override
            public <T> DataResult<Pair<Component, T>> decode(final DynamicOps<T> ops, final T input) {
                return origCodec.decode(ops, input);
            }
            
            @Override
            public <T> DataResult<T> encode(final Component input, final DynamicOps<T> ops, final T prefix) {
                net.kyori.adventure.text.Component adventureComponent;
                if (input instanceof final AdventureComponent adv) {
                    adventureComponent = adv.adventure$component();
                }
                else {
                    if (locale == null || !(input.getContents() instanceof TranslatableContents) || !PaperAdventure.hasAnyTranslations()) {
                        return origCodec.encode(input, ops, prefix);
                    }
                    adventureComponent = PaperAdventure.asAdventure(input);
                }
                return PaperAdventure.localizedCodec(locale).encode(adventureComponent, ops, prefix);
            }
            
            @Override
            public String toString() {
                return origCodec.toString() + "[AdventureComponentAware]";
            }
        };
        return Codec.either(Codec.either(Codec.STRING, ExtraCodecs.nonEmptyList(codec.listOf())), codec2).xmap(either -> either.map(either1 -> either1.map(Component::literal, ComponentSerialization::createFromList), component -> component), component -> {
            final String string = component.tryCollapseToString();
            return (string != null) ? Either.left(Either.left(string)) : Either.right(component);
        });
    }
    
    private static void bootstrap(final ExtraCodecs.LateBoundIdMapper<String, MapCodec<? extends ComponentContents>> idMapper) {
        idMapper.put("text", PlainTextContents.MAP_CODEC);
        idMapper.put("translatable", TranslatableContents.MAP_CODEC);
        idMapper.put("keybind", KeybindContents.MAP_CODEC);
        idMapper.put("score", ScoreContents.MAP_CODEC);
        idMapper.put("selector", SelectorContents.MAP_CODEC);
        idMapper.put("nbt", NbtContents.MAP_CODEC);
        idMapper.put("object", ObjectContents.MAP_CODEC);
    }
    
    static {
        CODEC = Codec.recursive("Component", ComponentSerialization::createCodec);
        STREAM_CODEC = createTranslationAware(NbtAccounter::defaultQuota);
        OPTIONAL_STREAM_CODEC = ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs::optional);
        DONT_RENDER_TRANSLATABLES = ThreadLocal.withInitial(() -> false);
        TRUSTED_STREAM_CODEC = createTranslationAware(NbtAccounter::unlimitedHeap);
        TRUSTED_OPTIONAL_STREAM_CODEC = ComponentSerialization.TRUSTED_STREAM_CODEC.apply(ByteBufCodecs::optional);
        TRUSTED_CONTEXT_FREE_STREAM_CODEC = ByteBufCodecs.fromCodecTrusted(ComponentSerialization.CODEC);
        LOCALIZED_CODECS = new ConcurrentHashMap<Locale, Codec<Component>>();
    }
    
    static class FuzzyCodec<T> extends MapCodec<T>
    {
        private final Collection<MapCodec<? extends T>> codecs;
        private final Function<T, ? extends MapEncoder<? extends T>> encoderGetter;
        
        public FuzzyCodec(final Collection<MapCodec<? extends T>> codecs, final Function<T, ? extends MapEncoder<? extends T>> encoderGetter) {
            this.codecs = codecs;
            this.encoderGetter = encoderGetter;
        }
        
        @Override
        public <S> DataResult<T> decode(final DynamicOps<S> ops, final MapLike<S> input) {
            for (final MapDecoder<? extends T> mapDecoder : this.codecs) {
                final DataResult<? extends T> dataResult = mapDecoder.decode(ops, input);
                if (dataResult.result().isPresent()) {
                    return (DataResult<T>)dataResult;
                }
            }
            return DataResult.error(() -> "No matching codec found");
        }
        
        @Override
        public <S> RecordBuilder<S> encode(final T input, final DynamicOps<S> ops, final RecordBuilder<S> prefix) {
            final MapEncoder<T> mapEncoder = (MapEncoder<T>)this.encoderGetter.apply(input);
            return mapEncoder.encode(input, ops, prefix);
        }
        
        @Override
        public <S> Stream<S> keys(final DynamicOps<S> ops) {
            return this.codecs.stream().flatMap(mapCodec -> mapCodec.keys(ops)).distinct();
        }
        
        @Override
        public String toString() {
            return "FuzzyCodec[" + String.valueOf(this.codecs);
        }
    }
    
    static class StrictEither<T> extends MapCodec<T>
    {
        private final String typeFieldName;
        private final MapCodec<T> typed;
        private final MapCodec<T> fuzzy;
        
        public StrictEither(final String typeFieldName, final MapCodec<T> typed, final MapCodec<T> fuzzy) {
            this.typeFieldName = typeFieldName;
            this.typed = typed;
            this.fuzzy = fuzzy;
        }
        
        @Override
        public <O> DataResult<T> decode(final DynamicOps<O> ops, final MapLike<O> input) {
            return (input.get(this.typeFieldName) != null) ? this.typed.decode(ops, input) : this.fuzzy.decode(ops, input);
        }
        
        @Override
        public <O> RecordBuilder<O> encode(final T input, final DynamicOps<O> ops, final RecordBuilder<O> prefix) {
            return this.fuzzy.encode(input, ops, prefix);
        }
        
        @Override
        public <T1> Stream<T1> keys(final DynamicOps<T1> ops) {
            return Stream.concat((Stream<? extends T1>)this.typed.keys((DynamicOps<? extends T>)ops), (Stream<? extends T1>)this.fuzzy.keys((DynamicOps<? extends T>)ops)).distinct();
        }
    }
}
