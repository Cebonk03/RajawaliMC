/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;

final class DiskConfiguration$$Lambda
implements Function4 {
    private static transient /* synthetic */ String deYNwLyJOv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DiskConfiguration$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new DiskConfiguration((RuleBasedBlockStateProvider)object, (BlockPredicate)object2, (IntProvider)object3, (Integer)object4);
    }
}

