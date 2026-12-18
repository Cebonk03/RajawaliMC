// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.api.entity;

import net.minecraft.server.level.ServerPlayer;

public abstract class AbstractServerEntity
{
    public abstract void sendChanges();
    
    public abstract boolean removePairing(final ServerPlayer p0);
    
    public abstract boolean addPairing(final ServerPlayer p0);
}
