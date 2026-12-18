/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block.impl;

import io.papermc.paper.annotation.GeneratedClass;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public class CraftFarm
extends CraftBlockData
implements Farmland {
    private static final IntegerProperty MOISTURE = FarmBlock.MOISTURE;
    private static transient /* synthetic */ String ZFWnulGCcT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftFarm(BlockState state) {
        super(state);
    }

    @Override
    public int getMoisture() {
        return this.get(MOISTURE);
    }

    @Override
    public void setMoisture(int moisture) {
        this.set(MOISTURE, moisture);
    }

    @Override
    public int getMaximumMoisture() {
        return CraftFarm.MOISTURE.max;
    }
}

