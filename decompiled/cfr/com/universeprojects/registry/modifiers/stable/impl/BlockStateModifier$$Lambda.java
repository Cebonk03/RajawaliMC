/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.registry.modifiers.stable.impl;

import com.google.common.base.Function;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

final class BlockStateModifier$$Lambda
implements Function {
    private static transient /* synthetic */ String wgBcbUwTXm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlockStateModifier$$Lambda() {
    }

    @Override
    public Object apply(Object object) {
        return new CraftBlockData((BlockState)object);
    }
}

