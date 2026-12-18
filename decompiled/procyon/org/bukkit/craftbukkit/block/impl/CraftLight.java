// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Light;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftLight extends CraftBlockData implements Light
{
    private static final IntegerProperty LEVEL;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftLight(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getLevel() {
        return this.get((Property<Integer>)CraftLight.LEVEL);
    }
    
    @Override
    public void setLevel(final int level) {
        this.set((Property<Comparable>)CraftLight.LEVEL, level);
    }
    
    @Override
    public int getMinimumLevel() {
        return CraftLight.LEVEL.min;
    }
    
    @Override
    public int getMaximumLevel() {
        return CraftLight.LEVEL.max;
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftLight.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftLight.WATERLOGGED, waterlogged);
    }
    
    static {
        LEVEL = LightBlock.LEVEL;
        WATERLOGGED = LightBlock.WATERLOGGED;
    }
}
