// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.WeightedPressurePlateBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.AnaloguePowerable;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftWeightedPressurePlate extends CraftBlockData implements AnaloguePowerable
{
    private static final IntegerProperty POWER;
    
    public CraftWeightedPressurePlate(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getPower() {
        return this.get((Property<Integer>)CraftWeightedPressurePlate.POWER);
    }
    
    @Override
    public void setPower(final int power) {
        this.set((Property<Comparable>)CraftWeightedPressurePlate.POWER, power);
    }
    
    @Override
    public int getMaximumPower() {
        return CraftWeightedPressurePlate.POWER.max;
    }
    
    static {
        POWER = WeightedPressurePlateBlock.POWER;
    }
}
