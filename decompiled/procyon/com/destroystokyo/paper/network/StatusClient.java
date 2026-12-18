// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.network;

public interface StatusClient extends NetworkClient
{
    default boolean isLegacy() {
        return false;
    }
}
