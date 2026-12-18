// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.SculkSensorBlock;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.SculkSensor;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftSculkSensor extends CraftBlockData implements SculkSensor
{
    private static final IntegerProperty POWER;
    private static final EnumProperty<SculkSensorPhase> PHASE;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftSculkSensor(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getPower() {
        return this.get((Property<Integer>)CraftSculkSensor.POWER);
    }
    
    @Override
    public void setPower(final int power) {
        this.set((Property<Comparable>)CraftSculkSensor.POWER, power);
    }
    
    @Override
    public int getMaximumPower() {
        return CraftSculkSensor.POWER.max;
    }
    
    @Override
    public Phase getSculkSensorPhase() {
        return this.get(CraftSculkSensor.PHASE, Phase.class);
    }
    
    @Override
    public void setSculkSensorPhase(final Phase phase) {
        Preconditions.checkArgument(phase != null, (Object)"phase cannot be null!");
        this.set(CraftSculkSensor.PHASE, (Enum<Enum>)phase);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftSculkSensor.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftSculkSensor.WATERLOGGED, waterlogged);
    }
    
    static {
        POWER = SculkSensorBlock.POWER;
        PHASE = SculkSensorBlock.PHASE;
        WATERLOGGED = SculkSensorBlock.WATERLOGGED;
    }
}
