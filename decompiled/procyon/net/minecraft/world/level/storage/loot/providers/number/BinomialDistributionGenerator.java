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
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.MapCodec;

record BinomialDistributionGenerator(NumberProvider n, NumberProvider p) implements NumberProvider {
    public static final MapCodec<BinomialDistributionGenerator> CODEC;
    
    @Override
    public LootNumberProviderType getType() {
        return NumberProviders.BINOMIAL;
    }
    
    @Override
    public int getInt(final LootContext lootContext) {
        final int _int = this.n.getInt(lootContext);
        final float _float = this.p.getFloat(lootContext);
        final RandomSource random = lootContext.getRandom();
        int i = 0;
        for (int i2 = 0; i2 < _int; ++i2) {
            if (random.nextFloat() < _float) {
                ++i;
            }
        }
        return i;
    }
    
    @Override
    public float getFloat(final LootContext lootContext) {
        return (float)this.getInt(lootContext);
    }
    
    public static BinomialDistributionGenerator binomial(final int n, final float p) {
        return new BinomialDistributionGenerator(ConstantValue.exactly((float)n), ConstantValue.exactly(p));
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Sets.union((Set<?>)this.n.getReferencedContextParams(), (Set<?>)this.p.getReferencedContextParams());
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(NumberProviders.CODEC.fieldOf("n").forGetter(BinomialDistributionGenerator::n), NumberProviders.CODEC.fieldOf("p").forGetter(BinomialDistributionGenerator::p)).apply(instance, BinomialDistributionGenerator::new));
    }
}
