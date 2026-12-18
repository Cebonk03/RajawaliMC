// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.persistence;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface PersistentDataViewHolder
{
    PersistentDataContainerView getPersistentDataContainer();
}
