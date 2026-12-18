/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import io.papermc.paper.datacomponent.item.AttackRange;
import org.bukkit.craftbukkit.util.Handleable;

public record PaperAttackRange(net.minecraft.world.item.component.AttackRange impl) implements AttackRange,
Handleable<net.minecraft.world.item.component.AttackRange>
{
    private static transient /* synthetic */ String oeejQhWHvR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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

    static final class BuilderImpl
    implements AttackRange.Builder {
        private float minReach = net.minecraft.world.item.component.AttackRange.CODEC_DEFAULT.minRange();
        private float maxReach = net.minecraft.world.item.component.AttackRange.CODEC_DEFAULT.maxRange();
        private float minCreativeReach = net.minecraft.world.item.component.AttackRange.CODEC_DEFAULT.minCreativeRange();
        private float maxCreativeReach = net.minecraft.world.item.component.AttackRange.CODEC_DEFAULT.maxCreativeRange();
        private float hitboxMargin = net.minecraft.world.item.component.AttackRange.CODEC_DEFAULT.hitboxMargin();
        private float mobFactor = net.minecraft.world.item.component.AttackRange.CODEC_DEFAULT.mobFactor();
        private static transient /* synthetic */ String QOmeFcTWWP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        @Override
        public AttackRange.Builder minReach(float minReach) {
            Preconditions.checkArgument(minReach >= 0.0f && minReach <= 64.0f, "minReach must be in range [0,64] was %s", (Object)Float.valueOf(minReach));
            this.minReach = minReach;
            return this;
        }

        @Override
        public AttackRange.Builder maxReach(float maxReach) {
            Preconditions.checkArgument(maxReach >= 0.0f && maxReach <= 64.0f, "maxReach must be in range [0,64] was %s", (Object)Float.valueOf(maxReach));
            this.maxReach = maxReach;
            return this;
        }

        @Override
        public AttackRange.Builder minCreativeReach(float minCreativeReach) {
            Preconditions.checkArgument(minCreativeReach >= 0.0f && minCreativeReach <= 64.0f, "minCreativeReach must be in range [0,64] was %s", (Object)Float.valueOf(minCreativeReach));
            this.minCreativeReach = minCreativeReach;
            return this;
        }

        @Override
        public AttackRange.Builder maxCreativeReach(float maxCreativeReach) {
            Preconditions.checkArgument(maxCreativeReach >= 0.0f && maxCreativeReach <= 64.0f, "maxCreativeReach must be in range [0,64] was %s", (Object)Float.valueOf(maxCreativeReach));
            this.maxCreativeReach = maxCreativeReach;
            return this;
        }

        @Override
        public AttackRange.Builder hitboxMargin(float hitboxMargin) {
            Preconditions.checkArgument(hitboxMargin >= 0.0f && hitboxMargin <= 1.0f, "hitboxMargin must be in range [0,1] was %s", (Object)Float.valueOf(hitboxMargin));
            this.hitboxMargin = hitboxMargin;
            return this;
        }

        @Override
        public AttackRange.Builder mobFactor(float mobFactor) {
            Preconditions.checkArgument(mobFactor >= 0.0f && mobFactor <= 2.0f, "mobFactor must be in range [0,2] was %s", (Object)Float.valueOf(mobFactor));
            this.mobFactor = mobFactor;
            return this;
        }

        @Override
        public AttackRange build() {
            return new PaperAttackRange(new net.minecraft.world.item.component.AttackRange(this.minReach, this.maxReach, this.minCreativeReach, this.maxCreativeReach, this.hitboxMargin, this.mobFactor));
        }
    }
}

