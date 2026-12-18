// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.AnaloguePowerable;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftTarget extends CraftBlockData implements AnaloguePowerable
{
    private static final IntegerProperty OUTPUT_POWER;
    
    public CraftTarget(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getPower() {
        return this.get((Property<Integer>)CraftTarget.OUTPUT_POWER);
    }
    
    @Override
    public void setPower(final int power) {
        this.set((Property<Comparable>)CraftTarget.OUTPUT_POWER, power);
    }
    
    @Override
    public int getMaximumPower() {
        return CraftTarget.OUTPUT_POWER.max;
    }
    
    static {
        OUTPUT_POWER = BlockStateProperties.POWER;
    }
}
