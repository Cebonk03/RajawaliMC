/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands.synchronization;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;

final class SingletonArgumentInfo$$Lambda
implements Function {
    private final Supplier arg$1;
    private static transient /* synthetic */ String ktiIqDCvtL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SingletonArgumentInfo$$Lambda(Supplier supplier) {
        this.arg$1 = supplier;
    }

    public Object apply(Object object) {
        return SingletonArgumentInfo.lambda$contextFree$0(this.arg$1, (CommandBuildContext)object);
    }
}

