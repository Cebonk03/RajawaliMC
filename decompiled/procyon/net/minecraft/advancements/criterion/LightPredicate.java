// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.Codec;

record LightPredicate(MinMaxBounds.Ints composite) {
    public static final Codec<LightPredicate> CODEC;
    
    public boolean matches(final ServerLevel level, final BlockPos pos) {
        return level.isLoaded(pos) && this.composite.matches(level.getMaxLocalRawBrightness(pos));
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(MinMaxBounds.Ints.CODEC.optionalFieldOf("light", MinMaxBounds.Ints.ANY).forGetter(LightPredicate::composite)).apply(instance, LightPredicate::new));
    }
    
    public static class Builder
    {
        private MinMaxBounds.Ints composite;
        
        public Builder() {
            this.composite = MinMaxBounds.Ints.ANY;
        }
        
        public static Builder light() {
            return new Builder();
        }
        
        public Builder setComposite(final MinMaxBounds.Ints composite) {
            this.composite = composite;
            return this;
        }
        
        public LightPredicate build() {
            return new LightPredicate(this.composite);
        }
    }
}
