// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.Property;
import org.bukkit.block.data.Bisected;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftWeatheringCopperStair extends CraftBlockData implements Stairs
{
    private static final EnumProperty<Direction> FACING;
    private static final EnumProperty<net.minecraft.world.level.block.state.properties.Half> HALF;
    private static final EnumProperty<StairsShape> SHAPE;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftWeatheringCopperStair(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftWeatheringCopperStair.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftWeatheringCopperStair.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftWeatheringCopperStair.FACING, BlockFace.class);
    }
    
    @Override
    public Bisected.Half getHalf() {
        return this.get(CraftWeatheringCopperStair.HALF, Bisected.Half.class);
    }
    
    @Override
    public void setHalf(final Bisected.Half half) {
        Preconditions.checkArgument(half != null, (Object)"half cannot be null!");
        this.set(CraftWeatheringCopperStair.HALF, (Enum<Enum>)half);
    }
    
    @Override
    public Shape getShape() {
        return this.get(CraftWeatheringCopperStair.SHAPE, Shape.class);
    }
    
    @Override
    public void setShape(final Shape shape) {
        Preconditions.checkArgument(shape != null, (Object)"shape cannot be null!");
        this.set(CraftWeatheringCopperStair.SHAPE, (Enum<Enum>)shape);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftWeatheringCopperStair.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftWeatheringCopperStair.WATERLOGGED, waterlogged);
    }
    
    static {
        FACING = StairBlock.FACING;
        HALF = StairBlock.HALF;
        SHAPE = StairBlock.SHAPE;
        WATERLOGGED = StairBlock.WATERLOGGED;
    }
}
