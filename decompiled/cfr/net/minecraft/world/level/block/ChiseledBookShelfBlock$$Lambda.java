/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.function.Consumer;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

final class ChiseledBookShelfBlock$$Lambda
implements Consumer {
    private final StateDefinition.Builder arg$1;
    private static transient /* synthetic */ String BvombfMeRY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ChiseledBookShelfBlock$$Lambda(StateDefinition.Builder builder) {
        this.arg$1 = builder;
    }

    public void accept(Object object) {
        ChiseledBookShelfBlock.lambda$createBlockStateDefinition$0(this.arg$1, (BooleanProperty)object);
    }
}

