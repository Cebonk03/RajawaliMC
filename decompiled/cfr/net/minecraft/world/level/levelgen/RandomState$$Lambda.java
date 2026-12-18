/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.RandomState;

final class RandomState$$Lambda
implements Function {
    private final RandomState arg$1;
    private final ResourceKey arg$2;
    private static transient /* synthetic */ String nzNzNbGhAx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RandomState$$Lambda(RandomState randomState, ResourceKey resourceKey) {
        this.arg$1 = randomState;
        this.arg$2 = resourceKey;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$getOrCreateNoise$0(this.arg$2, (ResourceKey)object);
    }
}

