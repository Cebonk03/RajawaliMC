// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Levelled;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftLiquid extends CraftBlockData implements Levelled
{
    private static final IntegerProperty LEVEL;
    
    public CraftLiquid(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getLevel() {
        return this.get((Property<Integer>)CraftLiquid.LEVEL);
    }
    
    @Override
    public void setLevel(final int level) {
        this.set((Property<Comparable>)CraftLiquid.LEVEL, level);
    }
    
    @Override
    public int getMinimumLevel() {
        return CraftLiquid.LEVEL.min;
    }
    
    @Override
    public int getMaximumLevel() {
        return CraftLiquid.LEVEL.max;
    }
    
    static {
        LEVEL = LiquidBlock.LEVEL;
    }
}
