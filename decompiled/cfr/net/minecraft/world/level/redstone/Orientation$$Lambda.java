/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.redstone;

import java.util.function.Predicate;
import net.minecraft.core.Direction;
import net.minecraft.world.level.redstone.Orientation;

final class Orientation$$Lambda
implements Predicate {
    private final Orientation arg$1;
    private static transient /* synthetic */ String ZmTQRBLbTc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Orientation$$Lambda(Orientation orientation) {
        this.arg$1 = orientation;
    }

    public boolean test(Object object) {
        return this.arg$1.lambda$new$2((Direction)object);
    }
}

