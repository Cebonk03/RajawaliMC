// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import net.minecraft.world.item.ItemStack;

public interface ChangePublisher<T>
{
    void subscribe(final ChangeSubscriber<T> p0, final int p1);
    
    int unsubscribe(final ChangeSubscriber<T> p0);
    
    default void unsubscribeWithData(final ChangeSubscriber<T> subscriber, final int index) {
        throw new UnsupportedOperationException("Only implemented for ItemStacks");
    }
    
    default boolean isSubscribedWithData(final ChangeSubscriber<ItemStack> subscriber, final int subscriberData) {
        throw new UnsupportedOperationException("Only implemented for ItemStacks");
    }
}
