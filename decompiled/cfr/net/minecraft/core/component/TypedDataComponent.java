/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record TypedDataComponent<T>(DataComponentType<T> type, T value) {
    public static final StreamCodec<RegistryFriendlyByteBuf, TypedDataComponent<?>> STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, TypedDataComponent<?>>(){
        private static transient /* synthetic */ String QTDyreYTKx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public TypedDataComponent<?> decode(RegistryFriendlyByteBuf buffer) {
            DataComponentType dataComponentType = (DataComponentType)DataComponentType.STREAM_CODEC.decode(buffer);
            return 1.decodeTyped(buffer, dataComponentType);
        }

        private static <T> TypedDataComponent<T> decodeTyped(RegistryFriendlyByteBuf buffer, DataComponentType<T> component) {
            return new TypedDataComponent<T>(component, component.streamCodec().decode(buffer));
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buffer, TypedDataComponent<?> value) {
            1.encodeCap(buffer, value);
        }

        private static <T> void encodeCap(RegistryFriendlyByteBuf buffer, TypedDataComponent<T> component) {
            DataComponentType.STREAM_CODEC.encode(buffer, component.type());
            component.type().streamCodec().encode(buffer, component.value());
        }
    };
    private static transient /* synthetic */ String mOrGCOFFtw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    static TypedDataComponent<?> fromEntryUnchecked(Map.Entry<DataComponentType<?>, Object> entry) {
        return TypedDataComponent.createUnchecked(entry.getKey(), entry.getValue());
    }

    public static <T> TypedDataComponent<T> createUnchecked(DataComponentType<T> type, Object value) {
        return new TypedDataComponent<Object>(type, value);
    }

    public void applyTo(PatchedDataComponentMap map) {
        map.set(this.type, this.value);
    }

    public <D> DataResult<D> encodeValue(DynamicOps<D> ops) {
        Codec<D> codec = this.type.codec();
        return codec == null ? DataResult.error(() -> "Component of type " + String.valueOf(this.type) + " is not encodable") : codec.encodeStart(ops, this.value);
    }

    @Override
    public String toString() {
        return String.valueOf(this.type) + "=>" + String.valueOf(this.value);
    }
}

