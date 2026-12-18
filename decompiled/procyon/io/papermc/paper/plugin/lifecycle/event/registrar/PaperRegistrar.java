// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.lifecycle.event.registrar;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;

@DefaultQualifier(NonNull.class)
public interface PaperRegistrar<O extends LifecycleEventOwner> extends Registrar
{
    void setCurrentContext(final O p0);
    
    default void invalidate() {
    }
}
