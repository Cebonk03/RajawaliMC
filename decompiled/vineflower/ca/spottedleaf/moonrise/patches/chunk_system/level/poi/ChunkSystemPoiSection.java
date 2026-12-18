package ca.spottedleaf.moonrise.patches.chunk_system.level.poi;

import java.util.Optional;
import net.minecraft.world.entity.ai.village.poi.PoiSection;

public interface ChunkSystemPoiSection {
   boolean moonrise$isEmpty();

   Optional<PoiSection> moonrise$asOptional();
}
