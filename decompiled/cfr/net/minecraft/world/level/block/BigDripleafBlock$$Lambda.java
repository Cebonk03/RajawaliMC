/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.BigDripleafBlock;
import net.minecraft.world.level.block.state.BlockState;

final class BigDripleafBlock$$Lambda
implements Function {
    private final Map arg$1;
    private static transient /* synthetic */ String YlTKpjfspc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BigDripleafBlock$$Lambda(Map map) {
        this.arg$1 = map;
    }

    public Object apply(Object object) {
        return BigDripleafBlock.lambda$makeShapes$1(this.arg$1, (BlockState)object);
    }
}

