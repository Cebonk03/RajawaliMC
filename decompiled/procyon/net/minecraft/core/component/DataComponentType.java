// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component;

import net.minecraft.util.Util;
import java.util.Objects;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.DataResult;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

public interface DataComponentType<T>
{
    public static final Codec<DataComponentType<?>> CODEC = Codec.lazyInitialized(() -> BuiltInRegistries.DATA_COMPONENT_TYPE.byNameCodec());
    public static final StreamCodec<RegistryFriendlyByteBuf, DataComponentType<?>> STREAM_CODEC = StreamCodec.recursive(streamCodec -> ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.DATA_COMPONENT_TYPE));
    public static final Codec<DataComponentType<?>> PERSISTENT_CODEC = DataComponentType.CODEC.validate(dataComponentType -> dataComponentType.isTransient() ? DataResult.error(() -> "Encountered transient component " + String.valueOf(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(dataComponentType))) : DataResult.success(dataComponentType));
    public static final Codec<Map<DataComponentType<?>, Object>> VALUE_MAP_CODEC = Codec.dispatchedMap(DataComponentType.PERSISTENT_CODEC, DataComponentType::codecOrThrow);
    
    default <T> Builder<T> builder() {
        return new Builder<T>();
    }
    
    int componentIndex();
    
    Codec<T> codec();
    
    default Codec<T> codecOrThrow() {
        final Codec<T> codec = this.codec();
        if (codec == null) {
            throw new IllegalStateException(String.valueOf(this) + " is not a persistent component");
        }
        return codec;
    }
    
    default boolean isTransient() {
        return this.codec() == null;
    }
    
    boolean ignoreSwapAnimation();
    
    StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec();
    
    public static class Builder<T>
    {
        private Codec<T> codec;
        private StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
        private boolean cacheEncoding;
        private boolean ignoreSwapAnimation;
        private int componentIndex;
        
        public Builder<T> index(final int index) {
            this.componentIndex = index;
            return this;
        }
        
        public Builder<T> persistent(final Codec<T> codec) {
            this.codec = codec;
            return this;
        }
        
        public Builder<T> networkSynchronized(final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
            this.streamCodec = streamCodec;
            return this;
        }
        
        public Builder<T> cacheEncoding() {
            this.cacheEncoding = true;
            return this;
        }
        
        public DataComponentType<T> build() {
            final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec = Objects.requireNonNullElseGet(this.streamCodec, () -> ByteBufCodecs.fromCodecWithRegistries((Codec<Object>)Objects.requireNonNull((Codec<T>)this.codec, "Missing Codec for component")));
            final Codec<T> codec = (this.cacheEncoding && this.codec != null) ? DataComponents.ENCODER_CACHE.wrap(this.codec) : this.codec;
            return new SimpleType<T>(codec, streamCodec, this.ignoreSwapAnimation, this.componentIndex);
        }
        
        public Builder<T> ignoreSwapAnimation() {
            this.ignoreSwapAnimation = true;
            return this;
        }
        
        static class SimpleType<T> implements DataComponentType<T>
        {
            private final Codec<T> codec;
            private final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
            private final boolean ignoreSwapAnimation;
            private final int componentIndex;
            
            SimpleType(final Codec<T> codec, final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, final boolean ignoreSwapAnimation, final int componentIndex) {
                this.codec = codec;
                this.streamCodec = streamCodec;
                this.ignoreSwapAnimation = ignoreSwapAnimation;
                this.componentIndex = componentIndex;
            }
            
            @Override
            public int componentIndex() {
                return this.componentIndex;
            }
            
            @Override
            public boolean ignoreSwapAnimation() {
                return this.ignoreSwapAnimation;
            }
            
            @Override
            public Codec<T> codec() {
                return this.codec;
            }
            
            @Override
            public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
                return this.streamCodec;
            }
            
            @Override
            public String toString() {
                return Util.getRegisteredName(BuiltInRegistries.DATA_COMPONENT_TYPE, this);
            }
        }
    }
}
