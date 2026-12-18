// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.thread.world;

import net.minecraft.server.level.ServerLevel;
import ca.spottedleaf.moonrise.common.util.TickThread;

public final class WorldThread extends TickThread
{
    public ServerLevel tickingLevel;
    
    public WorldThread(final String name) {
        super(name);
    }
    
    public WorldThread(final Runnable run, final String name) {
        super(run, name);
    }
}
