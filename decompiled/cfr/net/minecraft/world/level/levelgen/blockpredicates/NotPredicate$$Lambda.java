/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.blockpredicates.NotPredicate;

final class NotPredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String NLBSheRTwl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NotPredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return new NotPredicate((BlockPredicate)object);
    }
}

