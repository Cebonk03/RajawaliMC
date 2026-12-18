package ca.spottedleaf.moonrise.patches.chunk_tick_iteration;

import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerPlayer;

public interface ChunkTickDistanceManager {
   void moonrise$addPlayer(ServerPlayer var1, SectionPos var2);

   void moonrise$removePlayer(ServerPlayer var1, SectionPos var2);

   void moonrise$updatePlayer(ServerPlayer var1, SectionPos var2, SectionPos var3, boolean var4, boolean var5);

   boolean moonrise$hasAnyNearbyNarrow(int var1, int var2);
}
