/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.thread.world;

import ca.spottedleaf.moonrise.common.util.TickThread;
import net.minecraft.server.level.ServerLevel;

public final class WorldThread
extends TickThread {
    public ServerLevel tickingLevel;
    private static transient /* synthetic */ String uoHyvFlGgn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public WorldThread(String name) {
        super(name);
    }

    public WorldThread(Runnable run, String name) {
        super(run, name);
    }
}

