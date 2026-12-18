// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

record TypedDataComponent<T>(DataComponentType<T> type, T value) {
    public static final StreamCodec<RegistryFriendlyByteBuf, TypedDataComponent<?>> STREAM_CODEC;
    
    static TypedDataComponent<?> fromEntryUnchecked(final Map.Entry<DataComponentType<?>, Object> entry) {
        return createUnchecked(entry.getKey(), entry.getValue());
    }
    
    public static <T> TypedDataComponent<T> createUnchecked(final DataComponentType<T> type, final Object value) {
        return new TypedDataComponent<T>(type, (T)value);
    }
    
    public void applyTo(final PatchedDataComponentMap map) {
        map.set(this.type, this.value);
    }
    
    public <D> DataResult<D> encodeValue(final DynamicOps<D> ops) {
        final Codec<T> codec = this.type.codec();
        return (codec == null) ? DataResult.error(() -> "Component of type " + String.valueOf(this.type) + " is not encodable") : codec.encodeStart(ops, this.value);
    }
    
    @Override
    public String toString() {
        return String.valueOf(this.type) + "=>" + String.valueOf(this.value);
    }
    
    static {
        STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, TypedDataComponent<?>>() {
            @Override
            public TypedDataComponent<?> decode(final RegistryFriendlyByteBuf buffer) {
                final DataComponentType<?> dataComponentType = DataComponentType.STREAM_CODEC.decode(buffer);
                return decodeTyped(buffer, dataComponentType);
            }
            
            private static <T> TypedDataComponent<T> decodeTyped(final RegistryFriendlyByteBuf buffer, final DataComponentType<T> component) {
                return new TypedDataComponent<T>(component, component.streamCodec().decode(buffer));
            }
            
            @Override
            public void encode(final RegistryFriendlyByteBuf buffer, final TypedDataComponent<?> value) {
                encodeCap(buffer, value);
            }
            
            private static <T> void encodeCap(final RegistryFriendlyByteBuf buffer, final TypedDataComponent<T> component) {
                DataComponentType.STREAM_CODEC.encode(buffer, component.type());
                component.type().streamCodec().encode(buffer, component.value());
            }
        };
    }
}
