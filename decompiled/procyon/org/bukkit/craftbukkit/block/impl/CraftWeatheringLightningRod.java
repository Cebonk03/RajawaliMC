// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.DirectionalBlock;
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
import org.bukkit.block.data.type.LightningRod;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftWeatheringLightningRod extends CraftBlockData implements LightningRod
{
    private static final EnumProperty<Direction> FACING;
    private static final BooleanProperty POWERED;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftWeatheringLightningRod(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftWeatheringLightningRod.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian(), (Object)"Invalid face, only cartesian face are allowed for this property!");
        this.set(CraftWeatheringLightningRod.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftWeatheringLightningRod.FACING, BlockFace.class);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftWeatheringLightningRod.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftWeatheringLightningRod.POWERED, powered);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftWeatheringLightningRod.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftWeatheringLightningRod.WATERLOGGED, waterlogged);
    }
    
    static {
        FACING = DirectionalBlock.FACING;
        POWERED = LightningRodBlock.POWERED;
        WATERLOGGED = LightningRodBlock.WATERLOGGED;
    }
}
