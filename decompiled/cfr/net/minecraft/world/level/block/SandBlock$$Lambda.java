/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.level.block.SandBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class SandBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String GHsYZYKxsT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SandBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new SandBlock((ColorRGBA)object, (BlockBehaviour.Properties)object2);
    }
}

