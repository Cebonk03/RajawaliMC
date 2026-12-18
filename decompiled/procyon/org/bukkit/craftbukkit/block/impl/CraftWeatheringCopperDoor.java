// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.Property;
import org.bukkit.block.data.Bisected;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Door;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftWeatheringCopperDoor extends CraftBlockData implements Door
{
    private static final EnumProperty<Direction> FACING;
    private static final EnumProperty<DoubleBlockHalf> HALF;
    private static final EnumProperty<DoorHingeSide> HINGE;
    private static final BooleanProperty OPEN;
    private static final BooleanProperty POWERED;
    
    public CraftWeatheringCopperDoor(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftWeatheringCopperDoor.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftWeatheringCopperDoor.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftWeatheringCopperDoor.FACING, BlockFace.class);
    }
    
    @Override
    public Bisected.Half getHalf() {
        return this.get(CraftWeatheringCopperDoor.HALF, Bisected.Half.class);
    }
    
    @Override
    public void setHalf(final Bisected.Half half) {
        Preconditions.checkArgument(half != null, (Object)"half cannot be null!");
        this.set(CraftWeatheringCopperDoor.HALF, (Enum<Enum>)half);
    }
    
    @Override
    public Hinge getHinge() {
        return this.get(CraftWeatheringCopperDoor.HINGE, Hinge.class);
    }
    
    @Override
    public void setHinge(final Hinge hinge) {
        Preconditions.checkArgument(hinge != null, (Object)"hinge cannot be null!");
        this.set(CraftWeatheringCopperDoor.HINGE, (Enum<Enum>)hinge);
    }
    
    @Override
    public boolean isOpen() {
        return this.get((Property<Boolean>)CraftWeatheringCopperDoor.OPEN);
    }
    
    @Override
    public void setOpen(final boolean open) {
        this.set((Property<Comparable>)CraftWeatheringCopperDoor.OPEN, open);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftWeatheringCopperDoor.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftWeatheringCopperDoor.POWERED, powered);
    }
    
    static {
        FACING = DoorBlock.FACING;
        HALF = DoorBlock.HALF;
        HINGE = DoorBlock.HINGE;
        OPEN = DoorBlock.OPEN;
        POWERED = DoorBlock.POWERED;
    }
}
