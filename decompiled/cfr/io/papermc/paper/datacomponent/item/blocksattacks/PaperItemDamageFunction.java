/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item.blocksattacks;

import com.google.common.base.Preconditions;
import io.papermc.paper.datacomponent.item.blocksattacks.ItemDamageFunction;
import net.minecraft.world.item.component.BlocksAttacks;
import org.checkerframework.checker.index.qual.NonNegative;

public record PaperItemDamageFunction(BlocksAttacks.ItemDamageFunction internal) implements ItemDamageFunction
{
    private static transient /* synthetic */ String keqjQaAqvO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public @NonNegative float threshold() {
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
    public int damageToApply(float damage) {
        return this.internal.apply(damage);
    }

    static final class BuilderImpl
    implements ItemDamageFunction.Builder {
        private float threshold = BlocksAttacks.ItemDamageFunction.DEFAULT.threshold();
        private float base = BlocksAttacks.ItemDamageFunction.DEFAULT.base();
        private float factor = BlocksAttacks.ItemDamageFunction.DEFAULT.factor();
        private static transient /* synthetic */ String CrZnShwkSL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        @Override
        public ItemDamageFunction.Builder threshold(@NonNegative float threshold) {
            Preconditions.checkArgument(threshold >= 0.0f, "threshold must be non-negative, was %s", (Object)Float.valueOf(threshold));
            this.threshold = threshold;
            return this;
        }

        @Override
        public ItemDamageFunction.Builder base(float base) {
            this.base = base;
            return this;
        }

        @Override
        public ItemDamageFunction.Builder factor(float factor) {
            this.factor = factor;
            return this;
        }

        @Override
        public ItemDamageFunction build() {
            return new PaperItemDamageFunction(new BlocksAttacks.ItemDamageFunction(this.threshold, this.base, this.factor));
        }
    }
}

