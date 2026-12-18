// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.block.fluid;

import io.papermc.paper.block.fluid.type.PaperFlowingFluidData;
import io.papermc.paper.block.fluid.type.PaperFallingFluidData;
import org.bukkit.craftbukkit.util.CraftVector;
import net.minecraft.world.level.BlockGetter;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.craftbukkit.CraftWorld;
import com.google.common.base.Preconditions;
import org.bukkit.util.Vector;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.bukkit.craftbukkit.CraftFluid;
import org.bukkit.Fluid;
import net.minecraft.world.level.material.FluidState;

public class PaperFluidData implements FluidData
{
    private final FluidState state;
    
    protected PaperFluidData(final FluidState state) {
        this.state = state;
    }
    
    public FluidState getState() {
        return this.state;
    }
    
    @NotNull
    @Override
    public final Fluid getFluidType() {
        return CraftFluid.minecraftToBukkit(this.state.getType());
    }
    
    @NotNull
    @Override
    public PaperFluidData clone() {
        try {
            return (PaperFluidData)super.clone();
        }
        catch (final CloneNotSupportedException ex) {
            throw new AssertionError("Clone not supported", ex);
        }
    }
    
    @NotNull
    @Override
    public Vector computeFlowDirection(final Location location) {
        Preconditions.checkArgument(location.getWorld() != null, (Object)"Cannot compute flow direction on world-less location");
        return CraftVector.toBukkit(this.state.getFlow(((CraftWorld)location.getWorld()).getHandle(), CraftLocation.toBlockPosition(location)));
    }
    
    @Override
    public int getLevel() {
        return this.state.getAmount();
    }
    
    @Override
    public float computeHeight(@NotNull final Location location) {
        Preconditions.checkArgument(location.getWorld() != null, (Object)"Cannot compute height on world-less location");
        return this.state.getHeight(((CraftWorld)location.getWorld()).getHandle(), CraftLocation.toBlockPosition(location));
    }
    
    @Override
    public boolean isSource() {
        return this.state.isSource();
    }
    
    @Override
    public int hashCode() {
        return this.state.hashCode();
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj instanceof final PaperFluidData paperFluidData) {
            if (this.state.equals(paperFluidData.state)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public String toString() {
        return "PaperFluidData{" + String.valueOf(this.state);
    }
    
    public static PaperFluidData createData(final FluidState state) {
        if (state.isEmpty()) {
            return new PaperFluidData(state);
        }
        return state.isSource() ? new PaperFallingFluidData(state) : new PaperFlowingFluidData(state);
    }
}
