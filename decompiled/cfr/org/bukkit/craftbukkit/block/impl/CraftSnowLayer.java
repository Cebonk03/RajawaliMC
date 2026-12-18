/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block.impl;

import io.papermc.paper.annotation.GeneratedClass;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.bukkit.block.data.type.Snow;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public class CraftSnowLayer
extends CraftBlockData
implements Snow {
    private static final IntegerProperty LAYERS = SnowLayerBlock.LAYERS;
    private static transient /* synthetic */ String rsqhvuHqYW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSnowLayer(BlockState state) {
        super(state);
    }

    @Override
    public int getLayers() {
        return this.get(LAYERS);
    }

    @Override
    public void setLayers(int layers) {
        this.set(LAYERS, layers);
    }

    @Override
    public int getMinimumLayers() {
        return CraftSnowLayer.LAYERS.min;
    }

    @Override
    public int getMaximumLayers() {
        return CraftSnowLayer.LAYERS.max;
    }
}

