/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.attribute;

import com.google.common.collect.ImmutableBiMap;
import java.util.function.Function;
import net.minecraft.world.attribute.modifier.AttributeModifier;

final class AttributeType$$Lambda
implements Function {
    private final ImmutableBiMap arg$1;
    private static transient /* synthetic */ String BczfZkTFmz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AttributeType$$Lambda(ImmutableBiMap immutableBiMap) {
        this.arg$1 = immutableBiMap;
    }

    public Object apply(Object object) {
        return this.arg$1.get((AttributeModifier)object);
    }
}

