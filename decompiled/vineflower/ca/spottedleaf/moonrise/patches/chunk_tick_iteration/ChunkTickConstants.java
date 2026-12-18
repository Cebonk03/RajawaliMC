package ca.spottedleaf.moonrise.patches.chunk_tick_iteration;

public final class ChunkTickConstants {
   public static final int PLAYER_SPAWN_TRACK_RANGE = 8;
   public static final int NARROW_SPAWN_TRACK_RANGE = (int)Math.floor(8.0 / Math.sqrt(2.0) - 0.5);

   static {
      if (NARROW_SPAWN_TRACK_RANGE < 0) {
         throw new IllegalStateException();
      }
   }
}
