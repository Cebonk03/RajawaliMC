/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper;

import java.time.Instant;
import java.util.function.Function;

final class ServerBuildInfoImpl$$Lambda
implements Function {
    private static transient /* synthetic */ String oUtdZJZqpU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ServerBuildInfoImpl$$Lambda() {
    }

    public Object apply(Object object) {
        return Instant.parse((String)object);
    }
}

