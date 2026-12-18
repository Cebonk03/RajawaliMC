/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block.impl;

import io.papermc.paper.annotation.GeneratedClass;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.bukkit.block.data.type.Scaffolding;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public class CraftScaffolding
extends CraftBlockData
implements Scaffolding {
    private static final BooleanProperty BOTTOM = ScaffoldingBlock.BOTTOM;
    private static final IntegerProperty DISTANCE = ScaffoldingBlock.DISTANCE;
    private static final BooleanProperty WATERLOGGED = ScaffoldingBlock.WATERLOGGED;
    private static transient /* synthetic */ String kVuvJyOfND = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftScaffolding(BlockState state) {
        super(state);
    }

    @Override
    public boolean isBottom() {
        return this.get(BOTTOM);
    }

    @Override
    public void setBottom(boolean bottom) {
        this.set(BOTTOM, bottom);
    }

    @Override
    public int getDistance() {
        return this.get(DISTANCE);
    }

    @Override
    public void setDistance(int distance) {
        this.set(DISTANCE, distance);
    }

    @Override
    public int getMaximumDistance() {
        return CraftScaffolding.DISTANCE.max;
    }

    @Override
    public boolean isWaterlogged() {
        return this.get(WATERLOGGED);
    }

    @Override
    public void setWaterlogged(boolean waterlogged) {
        this.set(WATERLOGGED, waterlogged);
    }
}

