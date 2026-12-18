// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datapack;

import java.util.Collection;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface DatapackManager
{
    void refreshPacks();
    
    Datapack getPack(final String p0);
    
    Collection<Datapack> getPacks();
    
    Collection<Datapack> getEnabledPacks();
}
