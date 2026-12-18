/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util;

import com.universeprojects.util.ChangeSubscriber;
import net.minecraft.world.item.ItemStack;

public interface ChangePublisher<T> {
    public void subscribe(ChangeSubscriber<T> var1, int var2);

    public int unsubscribe(ChangeSubscriber<T> var1);

    default public void unsubscribeWithData(ChangeSubscriber<T> subscriber, int index) {
        throw new UnsupportedOperationException("Only implemented for ItemStacks");
    }

    default public boolean isSubscribedWithData(ChangeSubscriber<ItemStack> subscriber, int subscriberData) {
        throw new UnsupportedOperationException("Only implemented for ItemStacks");
    }
}

