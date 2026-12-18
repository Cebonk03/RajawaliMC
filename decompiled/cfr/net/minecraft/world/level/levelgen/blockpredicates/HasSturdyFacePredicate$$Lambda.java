/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.BiFunction;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.blockpredicates.HasSturdyFacePredicate;

final class HasSturdyFacePredicate$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String ocXaBEnNrz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HasSturdyFacePredicate$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new HasSturdyFacePredicate((Vec3i)object, (Direction)object2);
    }
}

