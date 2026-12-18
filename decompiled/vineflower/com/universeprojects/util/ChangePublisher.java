package com.universeprojects.util;

import net.minecraft.world.item.ItemStack;

public interface ChangePublisher<T> {
   void subscribe(ChangeSubscriber<T> var1, int var2);

   int unsubscribe(ChangeSubscriber<T> var1);

   default void unsubscribeWithData(ChangeSubscriber<T> subscriber, int index) {
      throw new UnsupportedOperationException("Only implemented for ItemStacks");
   }

   default boolean isSubscribedWithData(ChangeSubscriber<ItemStack> subscriber, int subscriberData) {
      throw new UnsupportedOperationException("Only implemented for ItemStacks");
   }
}
