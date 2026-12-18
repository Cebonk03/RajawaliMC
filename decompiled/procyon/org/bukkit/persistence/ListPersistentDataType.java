// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.persistence;

import org.jetbrains.annotations.NotNull;
import java.util.List;

public interface ListPersistentDataType<P, C> extends PersistentDataType<List<P>, List<C>>
{
    @NotNull
    PersistentDataType<P, C> elementType();
}
