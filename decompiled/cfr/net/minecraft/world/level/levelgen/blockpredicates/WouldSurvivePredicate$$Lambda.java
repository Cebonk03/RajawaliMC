/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.BiFunction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.WouldSurvivePredicate;

final class WouldSurvivePredicate$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String DGUfDBkckn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WouldSurvivePredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new WouldSurvivePredicate((Vec3i)object, (BlockState)object2);
    }
}

