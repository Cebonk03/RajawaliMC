/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.biome;

import java.util.function.Function;
import net.minecraft.world.level.biome.Climate;

final class Climate$RTree$$Lambda
implements Function {
    private final int arg$1;
    private static transient /* synthetic */ String XSdyovrImL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Climate$RTree$$Lambda(int n) {
        this.arg$1 = n;
    }

    public Object apply(Object object) {
        return Climate.RTree.lambda$build$2(this.arg$1, (Climate.RTree.SubTree)object);
    }
}

