/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.Function;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.blockpredicates.SolidPredicate;

final class SolidPredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String vEhPccAPQv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SolidPredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return new SolidPredicate((Vec3i)object);
    }
}

