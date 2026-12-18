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
public class CraftWeatheringLantern extends CraftBlockData implements Lantern
{
    private static final BooleanProperty HANGING;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftWeatheringLantern(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isHanging() {
        return this.get((Property<Boolean>)CraftWeatheringLantern.HANGING);
    }
    
    @Override
    public void setHanging(final boolean hanging) {
        this.set((Property<Comparable>)CraftWeatheringLantern.HANGING, hanging);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftWeatheringLantern.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftWeatheringLantern.WATERLOGGED, waterlogged);
    }
    
    static {
        HANGING = LanternBlock.HANGING;
        WATERLOGGED = LanternBlock.WATERLOGGED;
    }
}
