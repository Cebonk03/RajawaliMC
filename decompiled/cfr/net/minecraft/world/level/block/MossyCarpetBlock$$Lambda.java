/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.MossyCarpetBlock;
import net.minecraft.world.level.block.state.BlockState;

final class MossyCarpetBlock$$Lambda
implements Function {
    private final Map arg$1;
    private final Map arg$2;
    private static transient /* synthetic */ String ZFwsejRxvv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MossyCarpetBlock$$Lambda(Map map, Map map2) {
        this.arg$1 = map;
        this.arg$2 = map2;
    }

    public Object apply(Object object) {
        return MossyCarpetBlock.lambda$makeShapes$0(this.arg$1, this.arg$2, (BlockState)object);
    }
}

