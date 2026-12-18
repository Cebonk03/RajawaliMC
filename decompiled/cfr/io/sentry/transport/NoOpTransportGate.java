/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.transport;

import io.sentry.transport.ITransportGate;

public final class NoOpTransportGate
implements ITransportGate {
    private static final NoOpTransportGate instance = new NoOpTransportGate();
    private static transient /* synthetic */ String eItaIuKmgZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static NoOpTransportGate getInstance() {
        return instance;
    }

    private NoOpTransportGate() {
    }

    @Override
    public boolean isConnected() {
        return true;
    }
}

