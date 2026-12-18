/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function3;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FungusBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class FungusBlock$$Lambda
implements Function3 {
    private static transient /* synthetic */ String MTOCdGaadw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FungusBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new FungusBlock((ResourceKey)object, (Block)object2, (BlockBehaviour.Properties)object3);
    }
}

