/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block.impl;

import io.papermc.paper.annotation.GeneratedClass;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.bukkit.block.data.type.TurtleEgg;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public class CraftTurtleEgg
extends CraftBlockData
implements TurtleEgg {
    private static final IntegerProperty EGGS = TurtleEggBlock.EGGS;
    private static final IntegerProperty HATCH = TurtleEggBlock.HATCH;
    private static transient /* synthetic */ String PYelaUjbqu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftTurtleEgg(BlockState state) {
        super(state);
    }

    @Override
    public int getEggs() {
        return this.get(EGGS);
    }

    @Override
    public void setEggs(int eggs) {
        this.set(EGGS, eggs);
    }

    @Override
    public int getMinimumEggs() {
        return CraftTurtleEgg.EGGS.min;
    }

    @Override
    public int getMaximumEggs() {
        return CraftTurtleEgg.EGGS.max;
    }

    @Override
    public int getHatch() {
        return this.get(HATCH);
    }

    @Override
    public void setHatch(int hatch) {
        this.set(HATCH, hatch);
    }

    @Override
    public int getMaximumHatch() {
        return CraftTurtleEgg.HATCH.max;
    }
}

