// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Snow;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftSnowLayer extends CraftBlockData implements Snow
{
    private static final IntegerProperty LAYERS;
    
    public CraftSnowLayer(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getLayers() {
        return this.get((Property<Integer>)CraftSnowLayer.LAYERS);
    }
    
    @Override
    public void setLayers(final int layers) {
        this.set((Property<Comparable>)CraftSnowLayer.LAYERS, layers);
    }
    
    @Override
    public int getMinimumLayers() {
        return CraftSnowLayer.LAYERS.min;
    }
    
    @Override
    public int getMaximumLayers() {
        return CraftSnowLayer.LAYERS.max;
    }
    
    static {
        LAYERS = SnowLayerBlock.LAYERS;
    }
}
