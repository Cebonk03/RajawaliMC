// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.level.poi;

import net.minecraft.world.entity.ai.village.poi.PoiSection;
import java.util.Optional;

public interface ChunkSystemPoiSection
{
    boolean moonrise$isEmpty();
    
    Optional<PoiSection> moonrise$asOptional();
}
