// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.FlowerBedBlock;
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
import org.bukkit.block.data.type.FlowerBed;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftFlowerBed extends CraftBlockData implements FlowerBed
{
    private static final EnumProperty<Direction> FACING;
    private static final IntegerProperty AMOUNT;
    
    public CraftFlowerBed(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftFlowerBed.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftFlowerBed.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftFlowerBed.FACING, BlockFace.class);
    }
    
    @Override
    public int getFlowerAmount() {
        return this.get((Property<Integer>)CraftFlowerBed.AMOUNT);
    }
    
    @Override
    public void setFlowerAmount(final int flowerAmount) {
        this.set((Property<Comparable>)CraftFlowerBed.AMOUNT, flowerAmount);
    }
    
    @Override
    public int getMinimumFlowerAmount() {
        return CraftFlowerBed.AMOUNT.min;
    }
    
    @Override
    public int getMaximumFlowerAmount() {
        return CraftFlowerBed.AMOUNT.max;
    }
    
    static {
        FACING = FlowerBedBlock.FACING;
        AMOUNT = FlowerBedBlock.AMOUNT;
    }
}
