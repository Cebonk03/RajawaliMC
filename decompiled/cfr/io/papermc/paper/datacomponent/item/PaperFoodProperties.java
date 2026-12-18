/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import io.papermc.paper.datacomponent.item.FoodProperties;
import org.bukkit.craftbukkit.util.Handleable;

public record PaperFoodProperties(net.minecraft.world.food.FoodProperties impl) implements FoodProperties,
Handleable<net.minecraft.world.food.FoodProperties>
{
    private static transient /* synthetic */ String LFNyywivNa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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
    public FoodProperties.Builder toBuilder() {
        return new BuilderImpl().nutrition(this.nutrition()).saturation(this.saturation()).canAlwaysEat(this.canAlwaysEat());
    }

    @Override
    public net.minecraft.world.food.FoodProperties getHandle() {
        return this.impl;
    }

    static final class BuilderImpl
    implements FoodProperties.Builder {
        private boolean canAlwaysEat = false;
        private float saturation = 0.0f;
        private int nutrition = 0;
        private static transient /* synthetic */ String HMnDliKiXg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        @Override
        public FoodProperties.Builder canAlwaysEat(boolean canAlwaysEat) {
            this.canAlwaysEat = canAlwaysEat;
            return this;
        }

        @Override
        public FoodProperties.Builder saturation(float saturation) {
            this.saturation = saturation;
            return this;
        }

        @Override
        public FoodProperties.Builder nutrition(int nutrition) {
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

