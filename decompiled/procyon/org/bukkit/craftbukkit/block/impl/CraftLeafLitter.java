// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.LeafLitterBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.LeafLitter;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftLeafLitter extends CraftBlockData implements LeafLitter
{
    private static final EnumProperty<Direction> FACING;
    private static final IntegerProperty AMOUNT;
    
    public CraftLeafLitter(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftLeafLitter.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftLeafLitter.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftLeafLitter.FACING, BlockFace.class);
    }
    
    @Override
    public int getSegmentAmount() {
        return this.get((Property<Integer>)CraftLeafLitter.AMOUNT);
    }
    
    @Override
    public void setSegmentAmount(final int segmentAmount) {
        this.set((Property<Comparable>)CraftLeafLitter.AMOUNT, segmentAmount);
    }
    
    @Override
    public int getMinimumSegmentAmount() {
        return CraftLeafLitter.AMOUNT.min;
    }
    
    @Override
    public int getMaximumSegmentAmount() {
        return CraftLeafLitter.AMOUNT.max;
    }
    
    static {
        FACING = LeafLitterBlock.FACING;
        AMOUNT = LeafLitterBlock.AMOUNT;
    }
}
