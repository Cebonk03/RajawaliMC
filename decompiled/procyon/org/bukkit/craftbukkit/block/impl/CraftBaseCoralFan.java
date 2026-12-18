// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.BaseCoralPlantTypeBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftBaseCoralFan extends CraftBlockData implements Waterlogged
{
    private static final BooleanProperty WATERLOGGED;
    
    public CraftBaseCoralFan(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftBaseCoralFan.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftBaseCoralFan.WATERLOGGED, waterlogged);
    }
    
    static {
        WATERLOGGED = BaseCoralPlantTypeBlock.WATERLOGGED;
    }
}
