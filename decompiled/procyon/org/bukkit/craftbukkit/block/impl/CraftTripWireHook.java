// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.TripWireHookBlock;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.TripwireHook;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftTripWireHook extends CraftBlockData implements TripwireHook
{
    private static final BooleanProperty ATTACHED;
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty POWERED;
    
    public CraftTripWireHook(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isAttached() {
        return this.get((Property<Boolean>)CraftTripWireHook.ATTACHED);
    }
    
    @Override
    public void setAttached(final boolean attached) {
        this.set((Property<Comparable>)CraftTripWireHook.ATTACHED, attached);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftTripWireHook.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftTripWireHook.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftTripWireHook.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftTripWireHook.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftTripWireHook.POWERED, powered);
    }
    
    static {
        ATTACHED = TripWireHookBlock.ATTACHED;
        FACING = TripWireHookBlock.FACING;
        POWERED = TripWireHookBlock.POWERED;
    }
}
