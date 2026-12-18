// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.registry.modifiers.stable.impl;

import com.google.common.collect.UnmodifiableIterator;
import java.util.Iterator;
import com.universeprojects.util.BlockMasks;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;
import com.universeprojects.registry.modifiers.IRegistryModifier;

public final class BlockModifier implements IRegistryModifier
{
    @Override
    public void bootStrap() {
        for (final Block block : BuiltInRegistries.BLOCK) {
            for (final BlockState blockState : block.getStateDefinition().getPossibleStates()) {
                blockState.pathType = WalkNodeEvaluator.getPathTypeFromStateInternal(blockState);
                blockState.tagFlag = BlockMasks.init(blockState);
            }
        }
    }
}
