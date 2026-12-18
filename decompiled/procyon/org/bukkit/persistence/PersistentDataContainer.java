// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.persistence;

import java.io.IOException;
import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;
import io.papermc.paper.persistence.PersistentDataContainerView;

public interface PersistentDataContainer extends PersistentDataContainerView
{
     <P, C> void set(@NotNull final NamespacedKey p0, @NotNull final PersistentDataType<P, C> p1, @NotNull final C p2);
    
    void remove(@NotNull final NamespacedKey p0);
    
    void readFromBytes(final byte[] p0, final boolean p1) throws IOException;
    
    default void readFromBytes(final byte[] bytes) throws IOException {
        this.readFromBytes(bytes, true);
    }
}
