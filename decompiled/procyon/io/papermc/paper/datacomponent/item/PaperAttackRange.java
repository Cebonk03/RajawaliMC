// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.util.Handleable;

record PaperAttackRange(net.minecraft.world.item.component.AttackRange impl) implements AttackRange, Handleable<net.minecraft.world.item.component.AttackRange> {
    @Override
    public net.minecraft.world.item.component.AttackRange getHandle() {
        return this.impl;
    }
    
    @Override
    public float minReach() {
        return this.impl.minRange();
    }
    
    @Override
    public float maxReach() {
        return this.impl.maxRange();
    }
    
    @Override
    public float minCreativeReach() {
        return this.impl.minCreativeRange();
    }
    
    @Override
    public float maxCreativeReach() {
        return this.impl.maxCreativeRange();
    }
    
    @Override
    public float hitboxMargin() {
        return this.impl.hitboxMargin();
    }
    
    @Override
    public float mobFactor() {
        return this.impl.mobFactor();
    }
    
    static final class BuilderImpl implements Builder
    {
        private float minReach;
        private float maxReach;
        private float minCreativeReach;
        private float maxCreativeReach;
        private float hitboxMargin;
        private float mobFactor;
        
        BuilderImpl() {
            this.minReach = net.minecraft.world.item.component.AttackRange.CODEC_DEFAULT.minRange();
            this.maxReach = net.minecraft.world.item.component.AttackRange.CODEC_DEFAULT.maxRange();
            this.minCreativeReach = net.minecraft.world.item.component.AttackRange.CODEC_DEFAULT.minCreativeRange();
            this.maxCreativeReach = net.minecraft.world.item.component.AttackRange.CODEC_DEFAULT.maxCreativeRange();
            this.hitboxMargin = net.minecraft.world.item.component.AttackRange.CODEC_DEFAULT.hitboxMargin();
            this.mobFactor = net.minecraft.world.item.component.AttackRange.CODEC_DEFAULT.mobFactor();
        }
        
        @Override
        public Builder minReach(final float minReach) {
            Preconditions.checkArgument(minReach >= 0.0f && minReach <= 64.0f, "minReach must be in range [0,64] was %s", (Object)minReach);
            this.minReach = minReach;
            return this;
        }
        
        @Override
        public Builder maxReach(final float maxReach) {
            Preconditions.checkArgument(maxReach >= 0.0f && maxReach <= 64.0f, "maxReach must be in range [0,64] was %s", (Object)maxReach);
            this.maxReach = maxReach;
            return this;
        }
        
        @Override
        public Builder minCreativeReach(final float minCreativeReach) {
            Preconditions.checkArgument(minCreativeReach >= 0.0f && minCreativeReach <= 64.0f, "minCreativeReach must be in range [0,64] was %s", (Object)minCreativeReach);
            this.minCreativeReach = minCreativeReach;
            return this;
        }
        
        @Override
        public Builder maxCreativeReach(final float maxCreativeReach) {
            Preconditions.checkArgument(maxCreativeReach >= 0.0f && maxCreativeReach <= 64.0f, "maxCreativeReach must be in range [0,64] was %s", (Object)maxCreativeReach);
            this.maxCreativeReach = maxCreativeReach;
            return this;
        }
        
        @Override
        public Builder hitboxMargin(final float hitboxMargin) {
            Preconditions.checkArgument(hitboxMargin >= 0.0f && hitboxMargin <= 1.0f, "hitboxMargin must be in range [0,1] was %s", (Object)hitboxMargin);
            this.hitboxMargin = hitboxMargin;
            return this;
        }
        
        @Override
        public Builder mobFactor(final float mobFactor) {
            Preconditions.checkArgument(mobFactor >= 0.0f && mobFactor <= 2.0f, "mobFactor must be in range [0,2] was %s", (Object)mobFactor);
            this.mobFactor = mobFactor;
            return this;
        }
        
        @Override
        public AttackRange build() {
            return new PaperAttackRange(new net.minecraft.world.item.component.AttackRange(this.minReach, this.maxReach, this.minCreativeReach, this.maxCreativeReach, this.hitboxMargin, this.mobFactor));
        }
    }
}
