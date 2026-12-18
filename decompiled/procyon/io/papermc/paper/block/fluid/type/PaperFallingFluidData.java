// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.block.fluid.type;

import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import io.papermc.paper.block.fluid.PaperFluidData;

public class PaperFallingFluidData extends PaperFluidData implements FallingFluidData
{
    public PaperFallingFluidData(final FluidState state) {
        super(state);
    }
    
    @Override
    public boolean isFalling() {
        return this.getState().getValue((Property<Boolean>)FlowingFluid.FALLING);
    }
}
