// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftUntintedParticleLeaves extends CraftBlockData implements Leaves
{
    private static final IntegerProperty DISTANCE;
    private static final BooleanProperty PERSISTENT;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftUntintedParticleLeaves(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getDistance() {
        return this.get((Property<Integer>)CraftUntintedParticleLeaves.DISTANCE);
    }
    
    @Override
    public void setDistance(final int distance) {
        this.set((Property<Comparable>)CraftUntintedParticleLeaves.DISTANCE, distance);
    }
    
    @Override
    public int getMinimumDistance() {
        return CraftUntintedParticleLeaves.DISTANCE.min;
    }
    
    @Override
    public int getMaximumDistance() {
        return CraftUntintedParticleLeaves.DISTANCE.max;
    }
    
    @Override
    public boolean isPersistent() {
        return this.get((Property<Boolean>)CraftUntintedParticleLeaves.PERSISTENT);
    }
    
    @Override
    public void setPersistent(final boolean persistent) {
        this.set((Property<Comparable>)CraftUntintedParticleLeaves.PERSISTENT, persistent);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftUntintedParticleLeaves.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftUntintedParticleLeaves.WATERLOGGED, waterlogged);
    }
    
    static {
        DISTANCE = LeavesBlock.DISTANCE;
        PERSISTENT = LeavesBlock.PERSISTENT;
        WATERLOGGED = LeavesBlock.WATERLOGGED;
    }
}
