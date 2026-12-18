// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Repeater;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftRepeater extends CraftBlockData implements Repeater
{
    private static final IntegerProperty DELAY;
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty LOCKED;
    private static final BooleanProperty POWERED;
    
    public CraftRepeater(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getDelay() {
        return this.get((Property<Integer>)CraftRepeater.DELAY);
    }
    
    @Override
    public void setDelay(final int delay) {
        this.set((Property<Comparable>)CraftRepeater.DELAY, delay);
    }
    
    @Override
    public int getMinimumDelay() {
        return CraftRepeater.DELAY.min;
    }
    
    @Override
    public int getMaximumDelay() {
        return CraftRepeater.DELAY.max;
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftRepeater.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftRepeater.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftRepeater.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isLocked() {
        return this.get((Property<Boolean>)CraftRepeater.LOCKED);
    }
    
    @Override
    public void setLocked(final boolean locked) {
        this.set((Property<Comparable>)CraftRepeater.LOCKED, locked);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftRepeater.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftRepeater.POWERED, powered);
    }
    
    static {
        DELAY = RepeaterBlock.DELAY;
        FACING = HorizontalDirectionalBlock.FACING;
        LOCKED = RepeaterBlock.LOCKED;
        POWERED = DiodeBlock.POWERED;
    }
}
