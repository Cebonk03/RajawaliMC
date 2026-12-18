/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block.impl;

import io.papermc.paper.annotation.GeneratedClass;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.bukkit.block.data.type.Sapling;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public class CraftSapling
extends CraftBlockData
implements Sapling {
    private static final IntegerProperty STAGE = SaplingBlock.STAGE;
    private static transient /* synthetic */ String TeUTBuWADi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSapling(BlockState state) {
        super(state);
    }

    @Override
    public int getStage() {
        return this.get(STAGE);
    }

    @Override
    public void setStage(int stage) {
        this.set(STAGE, stage);
    }

    @Override
    public int getMaximumStage() {
        return CraftSapling.STAGE.max;
    }
}

