/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.thread.world.ticker;

import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerLevel;

public interface IWorldTicker {
    public void tick(BooleanSupplier var1, ServerLevel[] var2, int var3);
}

