/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import java.util.function.Function;
import net.minecraft.advancements.criterion.PlayerPredicate;
import net.minecraft.stats.StatType;

final class PlayerPredicate$StatMatcher$$Lambda
implements Function {
    private static transient /* synthetic */ String tVUWzBUXpH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PlayerPredicate$StatMatcher$$Lambda() {
    }

    public Object apply(Object object) {
        return PlayerPredicate.StatMatcher.createTypedCodec((StatType)object);
    }
}

