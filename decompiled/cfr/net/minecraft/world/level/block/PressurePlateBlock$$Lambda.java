/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;

final class PressurePlateBlock$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String sOPLFzZOIF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PressurePlateBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new PressurePlateBlock((BlockSetType)object, (BlockBehaviour.Properties)object2);
    }
}

