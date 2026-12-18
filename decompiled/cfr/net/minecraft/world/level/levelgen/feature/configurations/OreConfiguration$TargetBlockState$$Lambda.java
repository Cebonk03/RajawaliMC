/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;

final class OreConfiguration$TargetBlockState$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String dhuNTEmXdY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private OreConfiguration$TargetBlockState$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new OreConfiguration.TargetBlockState((RuleTest)object, (BlockState)object2);
    }
}

