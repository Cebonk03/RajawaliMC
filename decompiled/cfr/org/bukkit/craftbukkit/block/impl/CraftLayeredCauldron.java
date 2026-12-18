/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block.impl;

import io.papermc.paper.annotation.GeneratedClass;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.bukkit.block.data.Levelled;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public class CraftLayeredCauldron
extends CraftBlockData
implements Levelled {
    private static final IntegerProperty LEVEL = LayeredCauldronBlock.LEVEL;
    private static transient /* synthetic */ String GslgXLPHxK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftLayeredCauldron(BlockState state) {
        super(state);
    }

    @Override
    public int getLevel() {
        return this.get(LEVEL);
    }

    @Override
    public void setLevel(int level) {
        this.set(LEVEL, level);
    }

    @Override
    public int getMinimumLevel() {
        return CraftLayeredCauldron.LEVEL.min;
    }

    @Override
    public int getMaximumLevel() {
        return CraftLayeredCauldron.LEVEL.max;
    }
}

