/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration;

import io.papermc.paper.configuration.Configurations;
import java.lang.reflect.Type;
import java.util.function.Predicate;

final class Configurations$$Lambda
implements Predicate {
    private final Configurations arg$1;
    private static transient /* synthetic */ String UwZmZRFPYj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Configurations$$Lambda(Configurations configurations) {
        this.arg$1 = configurations;
    }

    public boolean test(Object object) {
        return this.arg$1.isConfigType((Type)object);
    }
}

