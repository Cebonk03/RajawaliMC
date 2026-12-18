// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component.predicates;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.List;
import net.minecraft.core.component.DataComponentGetter;
import java.util.function.Function;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.Map;
import com.mojang.serialization.Codec;

public interface DataComponentPredicate
{
    public static final Codec<Map<Type<?>, DataComponentPredicate>> CODEC = Codec.dispatchedMap(Type.CODEC, Type::codec);
    public static final StreamCodec<RegistryFriendlyByteBuf, Single<?>> SINGLE_STREAM_CODEC = Type.STREAM_CODEC.dispatch((Function<? super Single<?>, ? extends Type<?>>)Single::type, (Function<? super Type<?>, ? extends StreamCodec<? super RegistryFriendlyByteBuf, ? extends Single<?>>>)Type::singleStreamCodec);
    public static final StreamCodec<RegistryFriendlyByteBuf, Map<Type<?>, DataComponentPredicate>> STREAM_CODEC = DataComponentPredicate.SINGLE_STREAM_CODEC.apply(ByteBufCodecs.list(64)).map(list -> list.stream().collect(Collectors.toMap((Function<? super Object, ?>)Single::type, (Function<? super Object, ?>)Single::predicate)), map -> map.entrySet().stream().map(Single::fromEntry).toList());
    
    default MapCodec<Single<?>> singleCodec(final String name) {
        return Type.CODEC.dispatchMap(name, (Function<? super Single<?>, ? extends Type<?>>)Single::type, (Function<? super Type<?>, ? extends MapCodec<? extends Single<?>>>)Type::wrappedCodec);
    }
    
    boolean matches(final DataComponentGetter p0);
    
    public static final class AnyValueType extends TypeBase<AnyValue>
    {
        private final AnyValue predicate;
        
        public AnyValueType(final AnyValue codec) {
            super(MapCodec.unitCodec(codec));
            this.predicate = codec;
        }
        
        public AnyValue predicate() {
            return this.predicate;
        }
        
        public DataComponentType<?> componentType() {
            return this.predicate.type();
        }
        
        public static AnyValueType create(final DataComponentType<?> type) {
            return new AnyValueType(new AnyValue(type));
        }
    }
    
    public static final class ConcreteType<T extends DataComponentPredicate> extends TypeBase<T>
    {
        public ConcreteType(final Codec<T> codec) {
            super(codec);
        }
    }
    
    record Single<T extends DataComponentPredicate>(Type<T> type, T predicate) {
        static <T extends DataComponentPredicate> MapCodec<Single<T>> wrapCodec(final Type<T> type, final Codec<T> valueCodec) {
            return RecordCodecBuilder.mapCodec(instance -> instance.group(valueCodec.fieldOf("value").forGetter(Single::predicate)).apply(instance, predicate -> new Single(type, predicate)));
        }
        
        private static <T extends DataComponentPredicate> Single<T> fromEntry(final Map.Entry<Type<?>, T> entry) {
            return new Single<T>((Type<T>)entry.getKey(), entry.getValue());
        }
    }
    
    public interface Type<T extends DataComponentPredicate>
    {
        public static final Codec<Type<?>> CODEC = Codec.either(BuiltInRegistries.DATA_COMPONENT_PREDICATE_TYPE.byNameCodec(), BuiltInRegistries.DATA_COMPONENT_TYPE.byNameCodec()).xmap((Function<? super Either<Type<?>, DataComponentType<?>>, ? extends Type<?>>)Type::copyOrCreateType, (Function<? super Type<?>, ? extends Either<Type<?>, DataComponentType<?>>>)Type::unpackType);
        public static final StreamCodec<RegistryFriendlyByteBuf, Type<?>> STREAM_CODEC = ByteBufCodecs.either((StreamCodec<? super RegistryFriendlyByteBuf, Object>)ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.DATA_COMPONENT_PREDICATE_TYPE), (StreamCodec<? super RegistryFriendlyByteBuf, Object>)ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.DATA_COMPONENT_TYPE)).map((Function<? super Either<Object, Object>, ? extends Type<?>>)Type::copyOrCreateType, (Function<? super Type<?>, ? extends Either<Object, Object>>)Type::unpackType);
        
        default <T extends Type<?>> Either<T, DataComponentType<?>> unpackType(final T type) {
            Either<T, DataComponentType<?>> either;
            if (type instanceof final AnyValueType anyValueType) {
                either = Either.right(anyValueType.componentType());
            }
            else {
                either = Either.left(type);
            }
            return either;
        }
        
        default Type<?> copyOrCreateType(final Either<Type<?>, DataComponentType<?>> type) {
            return type.map(type1 -> type1, (Function<? super DataComponentType<?>, ? extends Type<?>>)AnyValueType::create);
        }
        
        Codec<T> codec();
        
        MapCodec<Single<T>> wrappedCodec();
        
        StreamCodec<RegistryFriendlyByteBuf, Single<T>> singleStreamCodec();
    }
    
    public abstract static class TypeBase<T extends DataComponentPredicate> implements Type<T>
    {
        private final Codec<T> codec;
        private final MapCodec<Single<T>> wrappedCodec;
        private final StreamCodec<RegistryFriendlyByteBuf, Single<T>> singleStreamCodec;
        
        public TypeBase(final Codec<T> codec) {
            this.codec = codec;
            this.wrappedCodec = Single.wrapCodec(this, codec);
            this.singleStreamCodec = ByteBufCodecs.fromCodecWithRegistries(codec).map(dataComponentPredicate -> new Single((Type<DataComponentPredicate>)this, dataComponentPredicate), (Function<? super Single<T>, ? extends T>)Single::predicate);
        }
        
        @Override
        public Codec<T> codec() {
            return this.codec;
        }
        
        @Override
        public MapCodec<Single<T>> wrappedCodec() {
            return this.wrappedCodec;
        }
        
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, Single<T>> singleStreamCodec() {
            return this.singleStreamCodec;
        }
    }
}
