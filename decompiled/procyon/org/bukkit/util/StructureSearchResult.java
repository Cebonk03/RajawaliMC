// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.util;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.bukkit.generator.structure.Structure;

public interface StructureSearchResult
{
    @NotNull
    Structure getStructure();
    
    @NotNull
    Location getLocation();
}
