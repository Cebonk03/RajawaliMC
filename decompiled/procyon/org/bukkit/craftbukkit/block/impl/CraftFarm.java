// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftFarm extends CraftBlockData implements Farmland
{
    private static final IntegerProperty MOISTURE;
    
    public CraftFarm(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getMoisture() {
        return this.get((Property<Integer>)CraftFarm.MOISTURE);
    }
    
    @Override
    public void setMoisture(final int moisture) {
        this.set((Property<Comparable>)CraftFarm.MOISTURE, moisture);
    }
    
    @Override
    public int getMaximumMoisture() {
        return CraftFarm.MOISTURE.max;
    }
    
    static {
        MOISTURE = FarmBlock.MOISTURE;
    }
}
