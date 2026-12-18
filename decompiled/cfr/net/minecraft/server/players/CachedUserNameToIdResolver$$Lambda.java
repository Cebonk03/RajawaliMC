/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.players;

import net.minecraft.server.players.CachedUserNameToIdResolver;

final class CachedUserNameToIdResolver$$Lambda
implements Runnable {
    private final CachedUserNameToIdResolver arg$1;
    private final String arg$2;
    private static transient /* synthetic */ String EACaZogreD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CachedUserNameToIdResolver$$Lambda(CachedUserNameToIdResolver cachedUserNameToIdResolver, String string) {
        this.arg$1 = cachedUserNameToIdResolver;
        this.arg$2 = string;
    }

    @Override
    public void run() {
        this.arg$1.lambda$save$2(this.arg$2);
    }
}

