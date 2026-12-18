// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.structure;

import java.io.OutputStream;
import java.io.InputStream;
import java.io.File;
import java.io.IOException;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;
import java.util.Map;

public interface StructureManager
{
    @NotNull
    Map<NamespacedKey, Structure> getStructures();
    
    @Nullable
    Structure getStructure(@NotNull final NamespacedKey p0);
    
    @Nullable
    Structure registerStructure(@NotNull final NamespacedKey p0, @NotNull final Structure p1);
    
    @Nullable
    Structure unregisterStructure(@NotNull final NamespacedKey p0);
    
    @Nullable
    Structure loadStructure(@NotNull final NamespacedKey p0, final boolean p1);
    
    @Nullable
    Structure loadStructure(@NotNull final NamespacedKey p0);
    
    void saveStructure(@NotNull final NamespacedKey p0);
    
    void saveStructure(@NotNull final NamespacedKey p0, @NotNull final Structure p1) throws IOException;
    
    void deleteStructure(@NotNull final NamespacedKey p0) throws IOException;
    
    void deleteStructure(@NotNull final NamespacedKey p0, final boolean p1) throws IOException;
    
    @NotNull
    File getStructureFile(@NotNull final NamespacedKey p0);
    
    @NotNull
    Structure loadStructure(@NotNull final File p0) throws IOException;
    
    @NotNull
    Structure loadStructure(@NotNull final InputStream p0) throws IOException;
    
    void saveStructure(@NotNull final File p0, @NotNull final Structure p1) throws IOException;
    
    void saveStructure(@NotNull final OutputStream p0, @NotNull final Structure p1) throws IOException;
    
    @NotNull
    Structure createStructure();
    
    @NotNull
    Structure copy(@NotNull final Structure p0);
}
