// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.DriedGhastBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.DriedGhast;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftDriedGhast extends CraftBlockData implements DriedGhast
{
    private static final EnumProperty<Direction> FACING;
    private static final IntegerProperty HYDRATION_LEVEL;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftDriedGhast(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftDriedGhast.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftDriedGhast.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftDriedGhast.FACING, BlockFace.class);
    }
    
    @Override
    public int getHydration() {
        return this.get((Property<Integer>)CraftDriedGhast.HYDRATION_LEVEL);
    }
    
    @Override
    public void setHydration(final int hydration) {
        this.set((Property<Comparable>)CraftDriedGhast.HYDRATION_LEVEL, hydration);
    }
    
    @Override
    public int getMaximumHydration() {
        return CraftDriedGhast.HYDRATION_LEVEL.max;
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftDriedGhast.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftDriedGhast.WATERLOGGED, waterlogged);
    }
    
    static {
        FACING = HorizontalDirectionalBlock.FACING;
        HYDRATION_LEVEL = DriedGhastBlock.HYDRATION_LEVEL;
        WATERLOGGED = DriedGhastBlock.WATERLOGGED;
    }
}
