// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.persistence;

import java.io.IOException;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataContainer;
import java.util.Set;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface PersistentDataContainerView
{
     <P, C> boolean has(final NamespacedKey p0, final PersistentDataType<P, C> p1);
    
    boolean has(final NamespacedKey p0);
    
     <P, C> C get(final NamespacedKey p0, final PersistentDataType<P, C> p1);
    
     <P, C> C getOrDefault(final NamespacedKey p0, final PersistentDataType<P, C> p1, final C p2);
    
    Set<NamespacedKey> getKeys();
    
    boolean isEmpty();
    
    void copyTo(final PersistentDataContainer p0, final boolean p1);
    
    PersistentDataAdapterContext getAdapterContext();
    
    byte[] serializeToBytes() throws IOException;
    
    int getSize();
}
