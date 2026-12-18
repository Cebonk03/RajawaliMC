/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.Function;
import net.minecraft.world.level.block.Block;

final class BlockTypes$$Lambda
implements Function {
    private static transient /* synthetic */ String tBaxTlybBe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BlockTypes$$Lambda() {
    }

    public Object apply(Object object) {
        return ((Block)object).codec();
    }
}

