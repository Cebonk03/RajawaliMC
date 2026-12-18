// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.lifecycle.event.types;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;

@DefaultQualifier(NonNull.class)
public interface OwnerAwareLifecycleEvent<O extends LifecycleEventOwner> extends LifecycleEvent
{
    void setOwner(final O p0);
    
    O castOwner(final LifecycleEventOwner p0);
}
