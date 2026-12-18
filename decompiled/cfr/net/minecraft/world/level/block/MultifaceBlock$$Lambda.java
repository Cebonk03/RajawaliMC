/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.Predicate;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.MultifaceBlock;

final class MultifaceBlock$$Lambda
implements Predicate {
    private final MultifaceBlock arg$1;
    private static transient /* synthetic */ String CALvkZyZyE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MultifaceBlock$$Lambda(MultifaceBlock multifaceBlock) {
        this.arg$1 = multifaceBlock;
    }

    public boolean test(Object object) {
        return this.arg$1.isFaceSupported((Direction)object);
    }
}

