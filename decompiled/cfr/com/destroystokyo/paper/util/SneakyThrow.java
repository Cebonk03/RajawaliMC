/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.util;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
public final class SneakyThrow {
    private static transient /* synthetic */ String hnxZIonbyI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void sneaky(Throwable exception) {
        SneakyThrow.throwSneaky(exception);
    }

    private static <T extends Throwable> void throwSneaky(Throwable exception) throws T {
        throw exception;
    }
}

