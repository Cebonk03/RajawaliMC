/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.util;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public final class StringPool {
    private final Map<String, String> pool;
    private static transient /* synthetic */ String pLrYMglIJq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public StringPool() {
        this(new HashMap<String, String>());
    }

    public StringPool(Map<String, String> map) {
        this.pool = map;
    }

    public String string(String string) {
        return this.pool.computeIfAbsent(string, Function.identity());
    }
}

