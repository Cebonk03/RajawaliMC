/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot;

import java.util.function.Function;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulator;

final class ContainerComponentManipulators$$Lambda
implements Function {
    private static transient /* synthetic */ String BTxmHhpRts = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ContainerComponentManipulators$$Lambda() {
    }

    public Object apply(Object object) {
        return ((ContainerComponentManipulator)object).type();
    }
}

