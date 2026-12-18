package gg.hoplite.silvera.structure;

import org.jetbrains.annotations.NotNull;

public record StructureBounds(@NotNull StructureBounds.ChunkBound a, @NotNull StructureBounds.ChunkBound b) {
   public record ChunkBound(int x, int y) {
   }
}
