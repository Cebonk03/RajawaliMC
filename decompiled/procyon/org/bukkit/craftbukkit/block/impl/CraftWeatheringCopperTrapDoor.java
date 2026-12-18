// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.properties.Property;
import org.bukkit.block.data.Bisected;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.TrapDoor;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftWeatheringCopperTrapDoor extends CraftBlockData implements TrapDoor
{
    private static final EnumProperty<Direction> FACING;
    private static final EnumProperty<net.minecraft.world.level.block.state.properties.Half> HALF;
    private static final BooleanProperty OPEN;
    private static final BooleanProperty POWERED;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftWeatheringCopperTrapDoor(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftWeatheringCopperTrapDoor.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftWeatheringCopperTrapDoor.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftWeatheringCopperTrapDoor.FACING, BlockFace.class);
    }
    
    @Override
    public Bisected.Half getHalf() {
        return this.get(CraftWeatheringCopperTrapDoor.HALF, Bisected.Half.class);
    }
    
    @Override
    public void setHalf(final Bisected.Half half) {
        Preconditions.checkArgument(half != null, (Object)"half cannot be null!");
        this.set(CraftWeatheringCopperTrapDoor.HALF, (Enum<Enum>)half);
    }
    
    @Override
    public boolean isOpen() {
        return this.get((Property<Boolean>)CraftWeatheringCopperTrapDoor.OPEN);
    }
    
    @Override
    public void setOpen(final boolean open) {
        this.set((Property<Comparable>)CraftWeatheringCopperTrapDoor.OPEN, open);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftWeatheringCopperTrapDoor.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftWeatheringCopperTrapDoor.POWERED, powered);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftWeatheringCopperTrapDoor.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftWeatheringCopperTrapDoor.WATERLOGGED, waterlogged);
    }
    
    static {
        FACING = HorizontalDirectionalBlock.FACING;
        HALF = TrapDoorBlock.HALF;
        OPEN = TrapDoorBlock.OPEN;
        POWERED = TrapDoorBlock.POWERED;
        WATERLOGGED = TrapDoorBlock.WATERLOGGED;
    }
}
