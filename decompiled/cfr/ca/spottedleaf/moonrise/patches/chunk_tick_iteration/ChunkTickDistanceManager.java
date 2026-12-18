/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_tick_iteration;

import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerPlayer;

public interface ChunkTickDistanceManager {
    public void moonrise$addPlayer(ServerPlayer var1, SectionPos var2);

    public void moonrise$removePlayer(ServerPlayer var1, SectionPos var2);

    public void moonrise$updatePlayer(ServerPlayer var1, SectionPos var2, SectionPos var3, boolean var4, boolean var5);

    public boolean moonrise$hasAnyNearbyNarrow(int var1, int var2);
}

