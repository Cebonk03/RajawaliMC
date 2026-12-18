/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.ToIntFunction;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.state.BlockState;

final class GlowLichenBlock$$Lambda
implements ToIntFunction {
    private final int arg$1;
    private static transient /* synthetic */ String VmYkHBhfNE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private GlowLichenBlock$$Lambda(int n) {
        this.arg$1 = n;
    }

    public int applyAsInt(Object object) {
        return GlowLichenBlock.lambda$emission$0(this.arg$1, (BlockState)object);
    }
}

