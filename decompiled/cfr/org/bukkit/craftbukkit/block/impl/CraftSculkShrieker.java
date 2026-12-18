/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block.impl;

import io.papermc.paper.annotation.GeneratedClass;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.bukkit.block.data.type.SculkShrieker;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public class CraftSculkShrieker
extends CraftBlockData
implements SculkShrieker {
    private static final BooleanProperty CAN_SUMMON = SculkShriekerBlock.CAN_SUMMON;
    private static final BooleanProperty SHRIEKING = SculkShriekerBlock.SHRIEKING;
    private static final BooleanProperty WATERLOGGED = SculkShriekerBlock.WATERLOGGED;
    private static transient /* synthetic */ String FQkddgwqXQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSculkShrieker(BlockState state) {
        super(state);
    }

    @Override
    public boolean isCanSummon() {
        return this.get(CAN_SUMMON);
    }

    @Override
    public void setCanSummon(boolean canSummon) {
        this.set(CAN_SUMMON, canSummon);
    }

    @Override
    public boolean isShrieking() {
        return this.get(SHRIEKING);
    }

    @Override
    public void setShrieking(boolean shrieking) {
        this.set(SHRIEKING, shrieking);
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

