// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import net.minecraft.util.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Function;
import net.minecraft.util.ExtraCodecs;
import java.util.Objects;
import com.google.common.collect.ImmutableBiMap;
import net.minecraft.world.attribute.modifier.AttributeModifier;
import java.util.Map;
import com.mojang.serialization.Codec;

record AttributeType<Value>(Codec<Value> valueCodec, Map<AttributeModifier.OperationId, AttributeModifier<Value, ?>> modifierLibrary, Codec<AttributeModifier<Value, ?>> modifierCodec, LerpFunction<Value> keyframeLerp, LerpFunction<Value> stateChangeLerp, LerpFunction<Value> spatialLerp, LerpFunction<Value> partialTickLerp) {
    public static <Value> AttributeType<Value> ofInterpolated(final Codec<Value> valueCodec, final Map<AttributeModifier.OperationId, AttributeModifier<Value, ?>> modifierLibrary, final LerpFunction<Value> lerp) {
        return ofInterpolated(valueCodec, modifierLibrary, lerp, lerp);
    }
    
    public static <Value> AttributeType<Value> ofInterpolated(final Codec<Value> valueCodec, final Map<AttributeModifier.OperationId, AttributeModifier<Value, ?>> modifierLibrary, final LerpFunction<Value> spatialLerp, final LerpFunction<Value> partialTickLerp) {
        return new AttributeType<Value>(valueCodec, modifierLibrary, createModifierCodec(modifierLibrary), spatialLerp, spatialLerp, spatialLerp, partialTickLerp);
    }
    
    public static <Value> AttributeType<Value> ofNotInterpolated(final Codec<Value> valueCodec, final Map<AttributeModifier.OperationId, AttributeModifier<Value, ?>> modifierLibrary) {
        return new AttributeType<Value>(valueCodec, modifierLibrary, createModifierCodec(modifierLibrary), LerpFunction.ofStep(1.0f), LerpFunction.ofStep(0.0f), LerpFunction.ofStep(0.5f), LerpFunction.ofStep(0.0f));
    }
    
    public static <Value> AttributeType<Value> ofNotInterpolated(final Codec<Value> valueCodec) {
        return ofNotInterpolated(valueCodec, Map.of());
    }
    
    private static <Value> Codec<AttributeModifier<Value, ?>> createModifierCodec(final Map<AttributeModifier.OperationId, AttributeModifier<Value, ?>> modifierLibrary) {
        final ImmutableBiMap<AttributeModifier.OperationId, AttributeModifier<Value, ?>> map = (ImmutableBiMap<AttributeModifier.OperationId, AttributeModifier<Value, ?>>)ImmutableBiMap.builder().put(AttributeModifier.OperationId.OVERRIDE, AttributeModifier.override()).putAll((Map<? extends AttributeModifier.OperationId, ? extends AttributeModifier<Object, Object>>)modifierLibrary).buildOrThrow();
        final Codec<AttributeModifier.OperationId> codec = AttributeModifier.OperationId.CODEC;
        final ImmutableBiMap<AttributeModifier.OperationId, AttributeModifier<Value, ?>> obj = map;
        Objects.requireNonNull(obj);
        final Function<Object, Object> idToValue = obj::get;
        final ImmutableBiMap<AttributeModifier<Value, ?>, AttributeModifier.OperationId> inverse = map.inverse();
        Objects.requireNonNull(inverse);
        return ExtraCodecs.idResolverCodec((Codec<Object>)codec, (Function<Object, AttributeModifier<Value, ?>>)idToValue, (Function<AttributeModifier<Value, ?>, Object>)inverse::get);
    }
    
    public void checkAllowedModifier(final AttributeModifier<Value, ?> modifier) {
        if (modifier != AttributeModifier.override() && !this.modifierLibrary.containsValue(modifier)) {
            throw new IllegalArgumentException("Modifier " + String.valueOf(modifier) + " is not valid for " + String.valueOf(this));
        }
    }
    
    @Override
    public String toString() {
        return Util.getRegisteredName(BuiltInRegistries.ATTRIBUTE_TYPE, this);
    }
}
