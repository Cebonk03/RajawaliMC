// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import org.jetbrains.annotations.Nullable;
import net.minecraft.world.item.ItemStack;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.Collection;
import java.util.ArrayList;
import org.jetbrains.annotations.NotNull;

public interface ChangeSubscriber<T>
{
    default <T> ChangeSubscriber<T> combine(final ChangeSubscriber<T> prevSubscriber, final int prevSData, @NotNull final ChangeSubscriber<T> newSubscriber, final int newSData) {
        if (prevSubscriber == null) {
            return newSubscriber;
        }
        if (prevSubscriber instanceof final Multi multi) {
            final ArrayList<ChangeSubscriber<T>> subscribers = new ArrayList<ChangeSubscriber<T>>((Collection<? extends ChangeSubscriber<T>>)multi.subscribers);
            final IntArrayList subscriberDatas = new IntArrayList(((Multi)prevSubscriber).subscriberDatas);
            subscribers.add(newSubscriber);
            subscriberDatas.add(newSData);
            return new Multi<T>(subscribers, subscriberDatas);
        }
        final ArrayList<ChangeSubscriber<T>> subscribers = new ArrayList<ChangeSubscriber<T>>();
        final IntArrayList subscriberDatas = new IntArrayList();
        subscribers.add(prevSubscriber);
        subscriberDatas.add(prevSData);
        subscribers.add(newSubscriber);
        subscriberDatas.add(newSData);
        return new Multi<T>(subscribers, subscriberDatas);
    }
    
    default <T> ChangeSubscriber<T> without(final ChangeSubscriber<T> prevSubscriber, final ChangeSubscriber<T> removedSubscriber) {
        return without(prevSubscriber, removedSubscriber, 0, false);
    }
    
    default <T> ChangeSubscriber<T> without(final ChangeSubscriber<T> prevSubscriber, final ChangeSubscriber<T> removedSubscriber, final int removedSubscriberData, final boolean matchData) {
        if (prevSubscriber == removedSubscriber) {
            return null;
        }
        if (!(prevSubscriber instanceof Multi)) {
            return prevSubscriber;
        }
        final Multi<T> multi = (Multi)prevSubscriber;
        final int index = multi.indexOf(removedSubscriber, removedSubscriberData, matchData);
        if (index == -1) {
            return prevSubscriber;
        }
        if (multi.subscribers.size() == 2) {
            return multi.subscribers.get(1 - index);
        }
        final ArrayList<ChangeSubscriber<T>> subscribers = new ArrayList<ChangeSubscriber<T>>(multi.subscribers);
        final IntArrayList subscriberDatas = new IntArrayList(multi.subscriberDatas);
        subscribers.remove(index);
        subscriberDatas.removeInt(index);
        return new Multi<T>(subscribers, subscriberDatas);
    }
    
    default <T> int dataWithout(final ChangeSubscriber<T> prevSubscriber, final ChangeSubscriber<T> removedSubscriber, final int subscriberData) {
        return dataWithout(prevSubscriber, removedSubscriber, subscriberData, 0, false);
    }
    
    default <T> int dataWithout(final ChangeSubscriber<T> prevSubscriber, final ChangeSubscriber<T> removedSubscriber, final int subscriberData, final int removedSubscriberData, final boolean matchData) {
        if (!(prevSubscriber instanceof Multi)) {
            return (prevSubscriber == removedSubscriber) ? 0 : subscriberData;
        }
        final Multi<T> multi = (Multi)prevSubscriber;
        final int index = multi.indexOf(removedSubscriber, removedSubscriberData, matchData);
        if (index == -1) {
            return subscriberData;
        }
        if (multi.subscribers.size() == 2) {
            return multi.subscriberDatas.getInt(1 - index);
        }
        return subscriberData;
    }
    
    default int dataOf(final ChangeSubscriber<?> subscribers, final ChangeSubscriber<?> subscriber, final int subscriberData) {
        int int1;
        if (subscribers instanceof final Multi multi2) {
            final Multi<?> multi = multi2;
            int1 = multi.subscriberDatas.getInt(multi.subscribers.indexOf(subscriber));
        }
        else {
            int1 = subscriberData;
        }
        return int1;
    }
    
    default int dataOfWithoutBounds(final ChangeSubscriber<?> subscribers, final ChangeSubscriber<?> subscriber, final int subscriberData) {
        if (subscribers instanceof final Multi multi2) {
            final Multi<?> multi = multi2;
            final int index = multi.subscribers.indexOf(subscriber);
            return (index == -1) ? -1 : multi.subscriberDatas.getInt(index);
        }
        return subscriberData;
    }
    
    default boolean containsSubscriber(final ChangeSubscriber<ItemStack> subscriber, final int subscriberData, final ChangeSubscriber<ItemStack> subscriber1, final int subscriberData1) {
        if (subscriber instanceof final Multi multi2) {
            final Multi<ItemStack> multi = multi2;
            return multi.indexOf(subscriber1, subscriberData1, true) != -1;
        }
        return subscriber == subscriber1 && subscriberData == subscriberData1;
    }
    
    void notify(@Nullable final T p0, final int p1);
    
    void forceUnsubscribe(final T p0, final int p1);
    
    public static class Multi<T> implements CountChangeSubscriber<T>, EnchantmentSubscriber<T>
    {
        private final ArrayList<ChangeSubscriber<T>> subscribers;
        private final IntArrayList subscriberDatas;
        
        public Multi(final ArrayList<ChangeSubscriber<T>> subscribers, final IntArrayList subscriberDatas) {
            this.subscribers = subscribers;
            this.subscriberDatas = subscriberDatas;
        }
        
        @Override
        public void notify(final T publisher, final int subscriberData) {
            final ArrayList<ChangeSubscriber<T>> changeSubscribers = this.subscribers;
            for (int i = 0; i < changeSubscribers.size(); ++i) {
                final ChangeSubscriber<T> subscriber = changeSubscribers.get(i);
                subscriber.notify(publisher, this.subscriberDatas.getInt(i));
            }
        }
        
        @Override
        public void forceUnsubscribe(final T publisher, final int subscriberData) {
            final ArrayList<ChangeSubscriber<T>> changeSubscribers = this.subscribers;
            for (int i = 0; i < changeSubscribers.size(); ++i) {
                final ChangeSubscriber<T> subscriber = changeSubscribers.get(i);
                subscriber.forceUnsubscribe(publisher, this.subscriberDatas.getInt(i));
            }
        }
        
        @Override
        public void notifyCount(final T publisher, final int subscriberData, final int newCount) {
            final ArrayList<ChangeSubscriber<T>> changeSubscribers = this.subscribers;
            for (int i = 0; i < changeSubscribers.size(); ++i) {
                final ChangeSubscriber<T> subscriber = changeSubscribers.get(i);
                if (subscriber instanceof final CountChangeSubscriber countChangeSubscriber2) {
                    final CountChangeSubscriber<T> countChangeSubscriber = countChangeSubscriber2;
                    countChangeSubscriber.notifyCount(publisher, this.subscriberDatas.getInt(i), newCount);
                }
            }
        }
        
        int indexOf(final ChangeSubscriber<T> subscriber, final int subscriberData, final boolean matchData) {
            if (!matchData) {
                return this.subscribers.indexOf(subscriber);
            }
            for (int i = 0; i < this.subscribers.size(); ++i) {
                if (this.subscribers.get(i) == subscriber && this.subscriberDatas.getInt(i) == subscriberData) {
                    return i;
                }
            }
            return -1;
        }
        
        @Override
        public void notifyAfterEnchantmentChange(final T publisher, final int subscriberData) {
            final ArrayList<ChangeSubscriber<T>> changeSubscribers = this.subscribers;
            for (int i = 0; i < changeSubscribers.size(); ++i) {
                final ChangeSubscriber<T> subscriber = changeSubscribers.get(i);
                if (subscriber instanceof final EnchantmentSubscriber enchantmentSubscriber2) {
                    final EnchantmentSubscriber<T> enchantmentSubscriber = enchantmentSubscriber2;
                    enchantmentSubscriber.notifyAfterEnchantmentChange(publisher, this.subscriberDatas.getInt(i));
                }
            }
        }
    }
    
    public interface CountChangeSubscriber<T> extends ChangeSubscriber<T>
    {
        void notifyCount(final T p0, final int p1, final int p2);
    }
    
    public interface EnchantmentSubscriber<T> extends ChangeSubscriber<T>
    {
        void notifyAfterEnchantmentChange(final T p0, final int p1);
    }
}
