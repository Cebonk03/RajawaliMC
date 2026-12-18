/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration;

final class BlockColumnConfiguration$$Lambda
implements Function4 {
    private static transient /* synthetic */ String HKwlNjxTmr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlockColumnConfiguration$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new BlockColumnConfiguration((List)object, (Direction)object2, (BlockPredicate)object3, (Boolean)object4);
    }
}

