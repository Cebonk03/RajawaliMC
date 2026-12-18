// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item.blocksattacks;

import com.google.common.base.Preconditions;
import net.minecraft.world.item.component.BlocksAttacks;

record PaperItemDamageFunction(BlocksAttacks.ItemDamageFunction internal) implements ItemDamageFunction {
    @Override
    public float threshold() {
        return this.internal.threshold();
    }
    
    @Override
    public float base() {
        return this.internal.base();
    }
    
    @Override
    public float factor() {
        return this.internal.factor();
    }
    
    @Override
    public int damageToApply(final float damage) {
        return this.internal.apply(damage);
    }
    
    static final class BuilderImpl implements Builder
    {
        private float threshold;
        private float base;
        private float factor;
        
        BuilderImpl() {
            this.threshold = BlocksAttacks.ItemDamageFunction.DEFAULT.threshold();
            this.base = BlocksAttacks.ItemDamageFunction.DEFAULT.base();
            this.factor = BlocksAttacks.ItemDamageFunction.DEFAULT.factor();
        }
        
        @Override
        public Builder threshold(final float threshold) {
            Preconditions.checkArgument(threshold >= 0.0f, "threshold must be non-negative, was %s", (Object)threshold);
            this.threshold = threshold;
            return this;
        }
        
        @Override
        public Builder base(final float base) {
            this.base = base;
            return this;
        }
        
        @Override
        public Builder factor(final float factor) {
            this.factor = factor;
            return this;
        }
        
        @Override
        public ItemDamageFunction build() {
            return new PaperItemDamageFunction(new BlocksAttacks.ItemDamageFunction(this.threshold, this.base, this.factor));
        }
    }
}
