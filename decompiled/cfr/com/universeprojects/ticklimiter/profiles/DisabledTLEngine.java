/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.ticklimiter.profiles;

import com.universeprojects.ticklimiter.AbstractTLEngine;

public final class DisabledTLEngine
extends AbstractTLEngine {
    private static transient /* synthetic */ String hnRKknozyD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DisabledTLEngine() {
        super(19.1);
    }

    @Override
    public boolean doTick(int tickCount, int ticksToSkip) {
        return true;
    }
}

