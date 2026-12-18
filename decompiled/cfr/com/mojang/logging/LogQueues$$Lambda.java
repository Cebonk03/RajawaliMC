/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.logging;

import com.mojang.logging.LogQueues;
import java.util.function.Function;

final class LogQueues$$Lambda
implements Function {
    private static transient /* synthetic */ String FSvKwzdmhT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LogQueues$$Lambda() {
    }

    public Object apply(Object object) {
        return LogQueues.lambda$getOrCreateQueue$0((String)object);
    }
}

