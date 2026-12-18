// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Scaffolding;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftScaffolding extends CraftBlockData implements Scaffolding
{
    private static final BooleanProperty BOTTOM;
    private static final IntegerProperty DISTANCE;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftScaffolding(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isBottom() {
        return this.get((Property<Boolean>)CraftScaffolding.BOTTOM);
    }
    
    @Override
    public void setBottom(final boolean bottom) {
        this.set((Property<Comparable>)CraftScaffolding.BOTTOM, bottom);
    }
    
    @Override
    public int getDistance() {
        return this.get((Property<Integer>)CraftScaffolding.DISTANCE);
    }
    
    @Override
    public void setDistance(final int distance) {
        this.set((Property<Comparable>)CraftScaffolding.DISTANCE, distance);
    }
    
    @Override
    public int getMaximumDistance() {
        return CraftScaffolding.DISTANCE.max;
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftScaffolding.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftScaffolding.WATERLOGGED, waterlogged);
    }
    
    static {
        BOTTOM = ScaffoldingBlock.BOTTOM;
        DISTANCE = ScaffoldingBlock.DISTANCE;
        WATERLOGGED = ScaffoldingBlock.WATERLOGGED;
    }
}
