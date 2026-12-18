// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.bukkit.craftbukkit.util.Handleable;

record PaperFoodProperties(net.minecraft.world.food.FoodProperties impl) implements FoodProperties, Handleable<net.minecraft.world.food.FoodProperties> {
    @Override
    public int nutrition() {
        return this.impl.nutrition();
    }
    
    @Override
    public float saturation() {
        return this.impl.saturation();
    }
    
    @Override
    public boolean canAlwaysEat() {
        return this.impl.canAlwaysEat();
    }
    
    @Override
    public Builder toBuilder() {
        return new BuilderImpl().nutrition(this.nutrition()).saturation(this.saturation()).canAlwaysEat(this.canAlwaysEat());
    }
    
    @Override
    public net.minecraft.world.food.FoodProperties getHandle() {
        return this.impl;
    }
    
    static final class BuilderImpl implements Builder
    {
        private boolean canAlwaysEat;
        private float saturation;
        private int nutrition;
        
        BuilderImpl() {
            this.canAlwaysEat = false;
            this.saturation = 0.0f;
            this.nutrition = 0;
        }
        
        @Override
        public Builder canAlwaysEat(final boolean canAlwaysEat) {
            this.canAlwaysEat = canAlwaysEat;
            return this;
        }
        
        @Override
        public Builder saturation(final float saturation) {
            this.saturation = saturation;
            return this;
        }
        
        @Override
        public Builder nutrition(final int nutrition) {
            Preconditions.checkArgument(nutrition >= 0, "nutrition must be non-negative, was %s", nutrition);
            this.nutrition = nutrition;
            return this;
        }
        
        @Override
        public FoodProperties build() {
            return new PaperFoodProperties(new net.minecraft.world.food.FoodProperties(this.nutrition, this.saturation, this.canAlwaysEat));
        }
    }
}
