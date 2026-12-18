// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SmallDripleafBlock;
import net.minecraft.world.level.block.state.properties.Property;
import org.bukkit.block.data.Bisected;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.SmallDripleaf;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftSmallDripleaf extends CraftBlockData implements SmallDripleaf
{
    private static final EnumProperty<Direction> FACING;
    private static final EnumProperty<DoubleBlockHalf> HALF;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftSmallDripleaf(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftSmallDripleaf.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftSmallDripleaf.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftSmallDripleaf.FACING, BlockFace.class);
    }
    
    @Override
    public Bisected.Half getHalf() {
        return this.get(CraftSmallDripleaf.HALF, Bisected.Half.class);
    }
    
    @Override
    public void setHalf(final Bisected.Half half) {
        Preconditions.checkArgument(half != null, (Object)"half cannot be null!");
        this.set(CraftSmallDripleaf.HALF, (Enum<Enum>)half);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftSmallDripleaf.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftSmallDripleaf.WATERLOGGED, waterlogged);
    }
    
    static {
        FACING = SmallDripleafBlock.FACING;
        HALF = DoublePlantBlock.HALF;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
    }
}
