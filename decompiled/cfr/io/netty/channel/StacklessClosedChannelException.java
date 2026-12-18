/*
 * Decompiled with CFR 0.152.
 */
package io.netty.channel;

import io.netty.util.internal.ThrowableUtil;
import java.nio.channels.ClosedChannelException;

final class StacklessClosedChannelException
extends ClosedChannelException {
    private static final long serialVersionUID = -2214806025529435136L;
    private static transient /* synthetic */ String TLfgfFxXEk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StacklessClosedChannelException() {
    }

    @Override
    public Throwable fillInStackTrace() {
        return this;
    }

    static StacklessClosedChannelException newInstance(Class<?> clazz, String method) {
        return ThrowableUtil.unknownStackTrace(new StacklessClosedChannelException(), clazz, method);
    }
}

