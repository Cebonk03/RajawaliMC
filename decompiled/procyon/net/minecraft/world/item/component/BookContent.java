// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.server.network.Filterable;
import java.util.List;

public interface BookContent<T, C>
{
    List<Filterable<T>> pages();
    
    C withReplacedPages(final List<Filterable<T>> p0);
}
