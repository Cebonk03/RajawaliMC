// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import java.util.Map;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.Structure;

public interface StructureAccess
{
    StructureStart getStartForStructure(final Structure p0);
    
    void setStartForStructure(final Structure p0, final StructureStart p1);
    
    LongSet getReferencesForStructure(final Structure p0);
    
    void addReferenceForStructure(final Structure p0, final long p1);
    
    Map<Structure, LongSet> getAllReferences();
    
    void setAllReferences(final Map<Structure, LongSet> p0);
}
