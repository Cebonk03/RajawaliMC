/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.animal.frog;

import java.util.function.Predicate;
import net.minecraft.world.entity.animal.frog.FrogAi;
import net.minecraft.world.item.ItemStack;

final class FrogAi$$Lambda
implements Predicate {
    private static transient /* synthetic */ String rkECZbadcI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FrogAi$$Lambda() {
    }

    public boolean test(Object object) {
        return FrogAi.lambda$getTemptations$9((ItemStack)object);
    }
}

