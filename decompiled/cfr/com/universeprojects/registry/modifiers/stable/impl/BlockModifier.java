/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.registry.modifiers.stable.impl;

import com.universeprojects.registry.modifiers.IRegistryModifier;
import com.universeprojects.util.BlockMasks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

public final class BlockModifier
implements IRegistryModifier {
    private static transient /* synthetic */ String YNkKyUBmkr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void bootStrap() {
        for (Block block : BuiltInRegistries.BLOCK) {
            for (BlockState blockState : block.getStateDefinition().getPossibleStates()) {
                blockState.pathType = WalkNodeEvaluator.getPathTypeFromStateInternal(blockState);
                blockState.tagFlag = BlockMasks.init(blockState);
            }
        }
    }
}

