// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.generator.structure;

import java.util.Collection;
import org.jetbrains.annotations.NotNull;
import org.bukkit.util.BoundingBox;
import org.bukkit.persistence.PersistentDataHolder;

public interface GeneratedStructure extends PersistentDataHolder
{
    @NotNull
    BoundingBox getBoundingBox();
    
    @NotNull
    Structure getStructure();
    
    @NotNull
    Collection<StructurePiece> getPieces();
}
