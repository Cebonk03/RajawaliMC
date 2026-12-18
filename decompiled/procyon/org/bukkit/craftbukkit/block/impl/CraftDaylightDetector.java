// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.DaylightDetectorBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.DaylightDetector;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftDaylightDetector extends CraftBlockData implements DaylightDetector
{
    private static final BooleanProperty INVERTED;
    private static final IntegerProperty POWER;
    
    public CraftDaylightDetector(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isInverted() {
        return this.get((Property<Boolean>)CraftDaylightDetector.INVERTED);
    }
    
    @Override
    public void setInverted(final boolean inverted) {
        this.set((Property<Comparable>)CraftDaylightDetector.INVERTED, inverted);
    }
    
    @Override
    public int getPower() {
        return this.get((Property<Integer>)CraftDaylightDetector.POWER);
    }
    
    @Override
    public void setPower(final int power) {
        this.set((Property<Comparable>)CraftDaylightDetector.POWER, power);
    }
    
    @Override
    public int getMaximumPower() {
        return CraftDaylightDetector.POWER.max;
    }
    
    static {
        INVERTED = DaylightDetectorBlock.INVERTED;
        POWER = DaylightDetectorBlock.POWER;
    }
}
