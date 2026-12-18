// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.TurtleEgg;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftTurtleEgg extends CraftBlockData implements TurtleEgg
{
    private static final IntegerProperty EGGS;
    private static final IntegerProperty HATCH;
    
    public CraftTurtleEgg(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getEggs() {
        return this.get((Property<Integer>)CraftTurtleEgg.EGGS);
    }
    
    @Override
    public void setEggs(final int eggs) {
        this.set((Property<Comparable>)CraftTurtleEgg.EGGS, eggs);
    }
    
    @Override
    public int getMinimumEggs() {
        return CraftTurtleEgg.EGGS.min;
    }
    
    @Override
    public int getMaximumEggs() {
        return CraftTurtleEgg.EGGS.max;
    }
    
    @Override
    public int getHatch() {
        return this.get((Property<Integer>)CraftTurtleEgg.HATCH);
    }
    
    @Override
    public void setHatch(final int hatch) {
        this.set((Property<Comparable>)CraftTurtleEgg.HATCH, hatch);
    }
    
    @Override
    public int getMaximumHatch() {
        return CraftTurtleEgg.HATCH.max;
    }
    
    static {
        EGGS = TurtleEggBlock.EGGS;
        HATCH = TurtleEggBlock.HATCH;
    }
}
