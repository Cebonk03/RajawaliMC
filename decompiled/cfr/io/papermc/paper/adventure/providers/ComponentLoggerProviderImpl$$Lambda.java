/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.adventure.providers;

import io.papermc.paper.adventure.providers.ComponentLoggerProviderImpl;
import java.util.function.Function;
import net.kyori.adventure.text.Component;

final class ComponentLoggerProviderImpl$$Lambda
implements Function {
    private final ComponentLoggerProviderImpl arg$1;
    private static transient /* synthetic */ String KKMGRFhakp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ComponentLoggerProviderImpl$$Lambda(ComponentLoggerProviderImpl componentLoggerProviderImpl) {
        this.arg$1 = componentLoggerProviderImpl;
    }

    public Object apply(Object object) {
        return this.arg$1.serialize((Component)object);
    }
}

