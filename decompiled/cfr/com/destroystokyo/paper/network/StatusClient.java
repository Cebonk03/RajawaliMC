/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.network;

import com.destroystokyo.paper.network.NetworkClient;

public interface StatusClient
extends NetworkClient {
    default public boolean isLegacy() {
        return false;
    }
}

