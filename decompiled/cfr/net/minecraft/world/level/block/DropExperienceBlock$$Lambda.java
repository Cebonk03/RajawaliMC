/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class DropExperienceBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String ijWFagIxEF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DropExperienceBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new DropExperienceBlock((IntProvider)object, (BlockBehaviour.Properties)object2);
    }
}

