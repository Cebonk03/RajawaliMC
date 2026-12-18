// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.thread.world.ticker;

import net.minecraft.server.level.ServerLevel;
import java.util.function.BooleanSupplier;

public interface IWorldTicker
{
    void tick(final BooleanSupplier p0, final ServerLevel[] p1, final int p2);
}
