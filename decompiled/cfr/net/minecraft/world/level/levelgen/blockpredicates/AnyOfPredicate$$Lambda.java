/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.List;
import java.util.function.Function;
import net.minecraft.world.level.levelgen.blockpredicates.AnyOfPredicate;

final class AnyOfPredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String tdGaeTJCPh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AnyOfPredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return new AnyOfPredicate((List)object);
    }
}

