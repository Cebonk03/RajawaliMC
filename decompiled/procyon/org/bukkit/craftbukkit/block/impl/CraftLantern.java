// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Lantern;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftLantern extends CraftBlockData implements Lantern
{
    private static final BooleanProperty HANGING;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftLantern(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isHanging() {
        return this.get((Property<Boolean>)CraftLantern.HANGING);
    }
    
    @Override
    public void setHanging(final boolean hanging) {
        this.set((Property<Comparable>)CraftLantern.HANGING, hanging);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftLantern.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftLantern.WATERLOGGED, waterlogged);
    }
    
    static {
        HANGING = LanternBlock.HANGING;
        WATERLOGGED = LanternBlock.WATERLOGGED;
    }
}
