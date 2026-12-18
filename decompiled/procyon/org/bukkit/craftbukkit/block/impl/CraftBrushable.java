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
import org.bukkit.block.data.Brushable;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftBrushable extends CraftBlockData implements Brushable
{
    private static final IntegerProperty DUSTED;
    
    public CraftBrushable(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getDusted() {
        return this.get((Property<Integer>)CraftBrushable.DUSTED);
    }
    
    @Override
    public void setDusted(final int dusted) {
        this.set((Property<Comparable>)CraftBrushable.DUSTED, dusted);
    }
    
    @Override
    public int getMaximumDusted() {
        return CraftBrushable.DUSTED.max;
    }
    
    static {
        DUSTED = BlockStateProperties.DUSTED;
    }
}
