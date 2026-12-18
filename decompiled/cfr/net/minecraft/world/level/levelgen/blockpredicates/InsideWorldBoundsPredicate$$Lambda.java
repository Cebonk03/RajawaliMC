/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.Function;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.blockpredicates.InsideWorldBoundsPredicate;

final class InsideWorldBoundsPredicate$$Lambda
implements Function {
    private static transient /* synthetic */ String KEcfGuIEhH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private InsideWorldBoundsPredicate$$Lambda() {
    }

    public Object apply(Object object) {
        return new InsideWorldBoundsPredicate((Vec3i)object);
    }
}

