// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.CalibratedSculkSensorBlock;
import org.bukkit.block.data.type.SculkSensor;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.CalibratedSculkSensor;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftCalibratedSculkSensor extends CraftBlockData implements CalibratedSculkSensor
{
    private static final EnumProperty<Direction> FACING;
    private static final IntegerProperty POWER;
    private static final EnumProperty<SculkSensorPhase> PHASE;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftCalibratedSculkSensor(final BlockState state) {
        super(state);
    }
    
    @Override
    public BlockFace getFacing() {
        return this.get(CraftCalibratedSculkSensor.FACING, BlockFace.class);
    }
    
    @Override
    public void setFacing(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.isCartesian() && blockFace.getModY() == 0, (Object)"Invalid face, only cartesian horizontal face are allowed for this property!");
        this.set(CraftCalibratedSculkSensor.FACING, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getFaces() {
        return this.getValues(CraftCalibratedSculkSensor.FACING, BlockFace.class);
    }
    
    @Override
    public int getPower() {
        return this.get((Property<Integer>)CraftCalibratedSculkSensor.POWER);
    }
    
    @Override
    public void setPower(final int power) {
        this.set((Property<Comparable>)CraftCalibratedSculkSensor.POWER, power);
    }
    
    @Override
    public int getMaximumPower() {
        return CraftCalibratedSculkSensor.POWER.max;
    }
    
    @Override
    public SculkSensor.Phase getSculkSensorPhase() {
        return this.get(CraftCalibratedSculkSensor.PHASE, SculkSensor.Phase.class);
    }
    
    @Override
    public void setSculkSensorPhase(final SculkSensor.Phase phase) {
        Preconditions.checkArgument(phase != null, (Object)"phase cannot be null!");
        this.set(CraftCalibratedSculkSensor.PHASE, (Enum<Enum>)phase);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftCalibratedSculkSensor.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftCalibratedSculkSensor.WATERLOGGED, waterlogged);
    }
    
    static {
        FACING = CalibratedSculkSensorBlock.FACING;
        POWER = SculkSensorBlock.POWER;
        PHASE = SculkSensorBlock.PHASE;
        WATERLOGGED = SculkSensorBlock.WATERLOGGED;
    }
}
