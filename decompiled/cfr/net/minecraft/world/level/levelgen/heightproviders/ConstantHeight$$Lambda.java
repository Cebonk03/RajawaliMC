/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.heightproviders;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.heightproviders.ConstantHeight;

final class ConstantHeight$$Lambda
implements Function {
    private static transient /* synthetic */ String fePnyTHgMH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConstantHeight$$Lambda() {
    }

    public Object apply(Object object) {
        return ((ConstantHeight)object).getValue();
    }
}

