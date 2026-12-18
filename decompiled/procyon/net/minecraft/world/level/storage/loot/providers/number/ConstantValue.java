// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.number;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

record ConstantValue(float value) implements NumberProvider {
    public static final MapCodec<ConstantValue> CODEC;
    public static final Codec<ConstantValue> INLINE_CODEC;
    
    @Override
    public LootNumberProviderType getType() {
        return NumberProviders.CONSTANT;
    }
    
    @Override
    public float getFloat(final LootContext lootContext) {
        return this.value;
    }
    
    public static ConstantValue exactly(final float value) {
        return new ConstantValue(value);
    }
    
    @Override
    public boolean equals(final Object other) {
        return this == other || (other != null && this.getClass() == other.getClass() && Float.compare(((ConstantValue)other).value, this.value) == 0);
    }
    
    @Override
    public int hashCode() {
        return (this.value != 0.0f) ? Float.floatToIntBits(this.value) : 0;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.FLOAT.fieldOf("value").forGetter(ConstantValue::value)).apply(instance, ConstantValue::new));
        INLINE_CODEC = Codec.FLOAT.xmap((Function<? super Object, ? extends ConstantValue>)ConstantValue::new, (Function<? super ConstantValue, ?>)ConstantValue::value);
    }
}
