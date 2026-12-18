// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.network;

import net.minecraft.network.Connection;

class PaperStatusClient extends PaperNetworkClient implements StatusClient
{
    PaperStatusClient(final Connection networkManager) {
        super(networkManager);
    }
}
