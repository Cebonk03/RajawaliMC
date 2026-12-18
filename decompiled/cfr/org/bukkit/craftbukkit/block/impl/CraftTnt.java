/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block.impl;

import io.papermc.paper.annotation.GeneratedClass;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.bukkit.block.data.type.TNT;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public class CraftTnt
extends CraftBlockData
implements TNT {
    private static final BooleanProperty UNSTABLE = TntBlock.UNSTABLE;
    private static transient /* synthetic */ String QtAURruehi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftTnt(BlockState state) {
        super(state);
    }

    @Override
    public boolean isUnstable() {
        return this.get(UNSTABLE);
    }

    @Override
    public void setUnstable(boolean unstable) {
        this.set(UNSTABLE, unstable);
    }
}

