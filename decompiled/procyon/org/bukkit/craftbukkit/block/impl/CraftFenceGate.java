// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Gate;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftFenceGate extends CraftBlockData implements Gate
{
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty IN_WALL;
    private static final BooleanProperty OPEN;
    private static final BooleanProperty POWERED;
    
    public CraftFenceGate(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftFenceGate.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftFenceGate.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftFenceGate.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isInWall() {
        return this.get((Property<Boolean>)CraftFenceGate.IN_WALL);
    }
    
    @Override
    public void setInWall(final boolean inWall) {
        this.set((Property<Comparable>)CraftFenceGate.IN_WALL, inWall);
    }
    
    @Override
    public boolean isOpen() {
        return this.get((Property<Boolean>)CraftFenceGate.OPEN);
    }
    
    @Override
    public void setOpen(final boolean open) {
        this.set((Property<Comparable>)CraftFenceGate.OPEN, open);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftFenceGate.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftFenceGate.POWERED, powered);
    }
    
    static {
        FACING = HorizontalDirectionalBlock.FACING;
        IN_WALL = FenceGateBlock.IN_WALL;
        OPEN = FenceGateBlock.OPEN;
        POWERED = FenceGateBlock.POWERED;
    }
}
