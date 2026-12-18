/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.consume_effects;

import java.util.function.Function;
import net.minecraft.world.item.consume_effects.ConsumeEffect;

final class ConsumeEffect$$Lambda
implements Function {
    private static transient /* synthetic */ String gkCesTcusl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConsumeEffect$$Lambda() {
    }

    public Object apply(Object object) {
        return ((ConsumeEffect.Type)object).streamCodec();
    }
}

