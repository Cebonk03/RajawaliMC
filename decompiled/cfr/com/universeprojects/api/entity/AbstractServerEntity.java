/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.api.entity;

import net.minecraft.server.level.ServerPlayer;

public abstract class AbstractServerEntity {
    public abstract void sendChanges();

    public abstract boolean removePairing(ServerPlayer var1);

    public abstract boolean addPairing(ServerPlayer var1);
}

