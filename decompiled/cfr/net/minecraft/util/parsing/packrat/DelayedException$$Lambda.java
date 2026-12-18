/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.parsing.packrat;

import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.util.parsing.packrat.DelayedException;

final class DelayedException$$Lambda
implements DelayedException {
    private final DynamicCommandExceptionType arg$1;
    private final String arg$2;
    private static transient /* synthetic */ String EJUTDZXQhk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DelayedException$$Lambda(DynamicCommandExceptionType dynamicCommandExceptionType, String string) {
        this.arg$1 = dynamicCommandExceptionType;
        this.arg$2 = string;
    }

    public Exception create(String string, int n) {
        return DelayedException.lambda$create$1(this.arg$1, this.arg$2, string, n);
    }
}

