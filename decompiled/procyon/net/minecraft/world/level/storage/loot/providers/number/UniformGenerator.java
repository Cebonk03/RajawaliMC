// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.providers.number;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.common.collect.Sets;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.MapCodec;

record UniformGenerator(NumberProvider min, NumberProvider max) implements NumberProvider {
    public static final MapCodec<UniformGenerator> CODEC;
    
    @Override
    public LootNumberProviderType getType() {
        return NumberProviders.UNIFORM;
    }
    
    public static UniformGenerator between(final float min, final float max) {
        return new UniformGenerator(ConstantValue.exactly(min), ConstantValue.exactly(max));
    }
    
    @Override
    public int getInt(final LootContext lootContext) {
        return Mth.nextInt(lootContext.getRandom(), this.min.getInt(lootContext), this.max.getInt(lootContext));
    }
    
    @Override
    public float getFloat(final LootContext lootContext) {
        return Mth.nextFloat(lootContext.getRandom(), this.min.getFloat(lootContext), this.max.getFloat(lootContext));
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Sets.union((Set<?>)this.min.getReferencedContextParams(), (Set<?>)this.max.getReferencedContextParams());
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(NumberProviders.CODEC.fieldOf("min").forGetter(UniformGenerator::min), NumberProviders.CODEC.fieldOf("max").forGetter(UniformGenerator::max)).apply(instance, UniformGenerator::new));
    }
}
