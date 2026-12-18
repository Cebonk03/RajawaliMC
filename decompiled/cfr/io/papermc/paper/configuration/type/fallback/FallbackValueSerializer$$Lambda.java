/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.type.fallback;

import io.papermc.paper.configuration.type.fallback.AutosavePeriod;
import io.papermc.paper.configuration.type.fallback.FallbackValue;
import io.papermc.paper.configuration.type.fallback.FallbackValueSerializer;
import java.util.Map;

final class FallbackValueSerializer$$Lambda
implements FallbackValueSerializer.FallbackCreator {
    private static transient /* synthetic */ String IKGkrAnfWO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FallbackValueSerializer$$Lambda() {
    }

    public FallbackValue create(Map map, Object object) {
        return new AutosavePeriod(map, object);
    }
}

