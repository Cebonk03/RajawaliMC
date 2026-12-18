// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Tilt;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.BigDripleaf;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftBigDripleaf extends CraftBlockData implements BigDripleaf
{
    private static final EnumProperty<Direction> FACING;
    private static final EnumProperty<net.minecraft.world.level.block.state.properties.Tilt> TILT;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftBigDripleaf(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftBigDripleaf.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftBigDripleaf.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftBigDripleaf.FACING, BlockFace.class);
    }
    
    @Override
    public Tilt getTilt() {
        return this.get(CraftBigDripleaf.TILT, Tilt.class);
    }
    
    @Override
    public void setTilt(final Tilt tilt) {
        Preconditions.checkArgument(tilt != null, (Object)"tilt cannot be null!");
        this.set(CraftBigDripleaf.TILT, (Enum<Enum>)tilt);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftBigDripleaf.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftBigDripleaf.WATERLOGGED, waterlogged);
    }
    
    static {
        FACING = HorizontalDirectionalBlock.FACING;
        TILT = BlockStateProperties.TILT;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
    }
}
