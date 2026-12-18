// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Levelled;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftLayeredCauldron extends CraftBlockData implements Levelled
{
    private static final IntegerProperty LEVEL;
    
    public CraftLayeredCauldron(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getLevel() {
        return this.get((Property<Integer>)CraftLayeredCauldron.LEVEL);
    }
    
    @Override
    public void setLevel(final int level) {
        this.set((Property<Comparable>)CraftLayeredCauldron.LEVEL, level);
    }
    
    @Override
    public int getMinimumLevel() {
        return CraftLayeredCauldron.LEVEL.min;
    }
    
    @Override
    public int getMaximumLevel() {
        return CraftLayeredCauldron.LEVEL.max;
    }
    
    static {
        LEVEL = LayeredCauldronBlock.LEVEL;
    }
}
