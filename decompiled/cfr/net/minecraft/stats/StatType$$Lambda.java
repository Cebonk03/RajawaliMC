/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.stats;

import java.util.function.Function;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.StatType;

final class StatType$$Lambda
implements Function {
    private final StatType arg$1;
    private final StatFormatter arg$2;
    private static transient /* synthetic */ String wqhavqaihp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StatType$$Lambda(StatType statType, StatFormatter statFormatter) {
        this.arg$1 = statType;
        this.arg$2 = statFormatter;
    }

    public Object apply(Object object) {
        return this.arg$1.lambda$get$0(this.arg$2, object);
    }
}

