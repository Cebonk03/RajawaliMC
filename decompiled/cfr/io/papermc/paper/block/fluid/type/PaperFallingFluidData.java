/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.block.fluid.type;

import io.papermc.paper.block.fluid.PaperFluidData;
import io.papermc.paper.block.fluid.type.FallingFluidData;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;

public class PaperFallingFluidData
extends PaperFluidData
implements FallingFluidData {
    private static transient /* synthetic */ String WEEyiszMAa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperFallingFluidData(FluidState state) {
        super(state);
    }

    @Override
    public boolean isFalling() {
        return this.getState().getValue(FlowingFluid.FALLING);
    }
}

