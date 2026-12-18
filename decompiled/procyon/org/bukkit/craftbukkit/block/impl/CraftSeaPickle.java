// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.SeaPickle;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftSeaPickle extends CraftBlockData implements SeaPickle
{
    private static final IntegerProperty PICKLES;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftSeaPickle(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getPickles() {
        return this.get((Property<Integer>)CraftSeaPickle.PICKLES);
    }
    
    @Override
    public void setPickles(final int pickles) {
        this.set((Property<Comparable>)CraftSeaPickle.PICKLES, pickles);
    }
    
    @Override
    public int getMinimumPickles() {
        return CraftSeaPickle.PICKLES.min;
    }
    
    @Override
    public int getMaximumPickles() {
        return CraftSeaPickle.PICKLES.max;
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftSeaPickle.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftSeaPickle.WATERLOGGED, waterlogged);
    }
    
    static {
        PICKLES = SeaPickleBlock.PICKLES;
        WATERLOGGED = SeaPickleBlock.WATERLOGGED;
    }
}
