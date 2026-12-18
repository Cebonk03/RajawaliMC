/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.placement;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement;

final class EnvironmentScanPlacement$$Lambda
implements Function4 {
    private static transient /* synthetic */ String BAYAfJaCYF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EnvironmentScanPlacement$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new EnvironmentScanPlacement((Direction)object, (BlockPredicate)object2, (BlockPredicate)object3, (Integer)object4);
    }
}

