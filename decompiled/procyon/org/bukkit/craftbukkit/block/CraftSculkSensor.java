// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import com.google.common.base.Preconditions;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.SculkSensor;
import net.minecraft.world.level.block.entity.SculkSensorBlockEntity;

public class CraftSculkSensor<T extends SculkSensorBlockEntity> extends CraftBlockEntityState<T> implements SculkSensor
{
    public CraftSculkSensor(final World world, final T blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftSculkSensor(final CraftSculkSensor<T> state, final Location location) {
        super(state, location);
    }
    
    @Override
    public int getLastVibrationFrequency() {
        return this.getSnapshot().getLastVibrationFrequency();
    }
    
    @Override
    public void setLastVibrationFrequency(final int lastVibrationFrequency) {
        Preconditions.checkArgument(0 <= lastVibrationFrequency && lastVibrationFrequency <= 15, (Object)"Vibration frequency must be between 0-15");
        this.getSnapshot().lastVibrationFrequency = lastVibrationFrequency;
    }
    
    @Override
    public CraftSculkSensor<T> copy() {
        return new CraftSculkSensor<T>(this, null);
    }
    
    @Override
    public CraftSculkSensor<T> copy(final Location location) {
        return new CraftSculkSensor<T>(this, location);
    }
    
    @Override
    public int getListenerRange() {
        return this.getSnapshot().getListener().getListenerRadius();
    }
    
    @Override
    public void setListenerRange(final int range) {
        Preconditions.checkArgument(range > 0, (Object)"Vibration listener range must be greater than 0");
        this.getSnapshot().rangeOverride = range;
    }
}
