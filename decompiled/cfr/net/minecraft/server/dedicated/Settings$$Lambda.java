/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.dedicated;

import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.server.dedicated.Settings;

final class Settings$$Lambda
implements Function {
    private final Function arg$1;
    private final UnaryOperator arg$2;
    private static transient /* synthetic */ String AqpluvMrim = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Settings$$Lambda(Function function, UnaryOperator unaryOperator) {
        this.arg$1 = function;
        this.arg$2 = unaryOperator;
    }

    public Object apply(Object object) {
        return Settings.lambda$get$2(this.arg$1, this.arg$2, (String)object);
    }
}

