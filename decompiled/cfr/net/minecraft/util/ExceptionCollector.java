/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import org.jspecify.annotations.Nullable;

public class ExceptionCollector<T extends Throwable> {
    private @Nullable T result;
    private static transient /* synthetic */ String RIUHSYAfDr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public void add(T exception) {
        if (this.result == null) {
            this.result = exception;
        } else {
            ((Throwable)this.result).addSuppressed((Throwable)exception);
        }
    }

    public void throwIfPresent() throws T {
        if (this.result != null) {
            throw this.result;
        }
    }
}

