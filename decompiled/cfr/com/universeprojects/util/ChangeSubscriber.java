/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.ArrayList;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ChangeSubscriber<T> {
    public static <T> ChangeSubscriber<T> combine(ChangeSubscriber<T> prevSubscriber, int prevSData, @NotNull ChangeSubscriber<T> newSubscriber, int newSData) {
        if (prevSubscriber == null) {
            return newSubscriber;
        }
        if (prevSubscriber instanceof Multi) {
            ArrayList subscribers = new ArrayList(((Multi)prevSubscriber).subscribers);
            IntArrayList subscriberDatas = new IntArrayList(((Multi)prevSubscriber).subscriberDatas);
            subscribers.add(newSubscriber);
            subscriberDatas.add(newSData);
            return new Multi(subscribers, subscriberDatas);
        }
        ArrayList subscribers = new ArrayList();
        IntArrayList subscriberDatas = new IntArrayList();
        subscribers.add(prevSubscriber);
        subscriberDatas.add(prevSData);
        subscribers.add(newSubscriber);
        subscriberDatas.add(newSData);
        return new Multi(subscribers, subscriberDatas);
    }

    public static <T> ChangeSubscriber<T> without(ChangeSubscriber<T> prevSubscriber, ChangeSubscriber<T> removedSubscriber) {
        return ChangeSubscriber.without(prevSubscriber, removedSubscriber, 0, false);
    }

    public static <T> ChangeSubscriber<T> without(ChangeSubscriber<T> prevSubscriber, ChangeSubscriber<T> removedSubscriber, int removedSubscriberData, boolean matchData) {
        if (prevSubscriber == removedSubscriber) {
            return null;
        }
        if (prevSubscriber instanceof Multi) {
            Multi multi = (Multi)prevSubscriber;
            int index = multi.indexOf(removedSubscriber, removedSubscriberData, matchData);
            if (index != -1) {
                if (multi.subscribers.size() == 2) {
                    return multi.subscribers.get(1 - index);
                }
                ArrayList subscribers = new ArrayList(multi.subscribers);
                IntArrayList subscriberDatas = new IntArrayList(multi.subscriberDatas);
                subscribers.remove(index);
                subscriberDatas.removeInt(index);
                return new Multi(subscribers, subscriberDatas);
            }
            return prevSubscriber;
        }
        return prevSubscriber;
    }

    public static <T> int dataWithout(ChangeSubscriber<T> prevSubscriber, ChangeSubscriber<T> removedSubscriber, int subscriberData) {
        return ChangeSubscriber.dataWithout(prevSubscriber, removedSubscriber, subscriberData, 0, false);
    }

    public static <T> int dataWithout(ChangeSubscriber<T> prevSubscriber, ChangeSubscriber<T> removedSubscriber, int subscriberData, int removedSubscriberData, boolean matchData) {
        if (prevSubscriber instanceof Multi) {
            Multi multi = (Multi)prevSubscriber;
            int index = multi.indexOf(removedSubscriber, removedSubscriberData, matchData);
            if (index != -1) {
                if (multi.subscribers.size() == 2) {
                    return multi.subscriberDatas.getInt(1 - index);
                }
                return subscriberData;
            }
            return subscriberData;
        }
        return prevSubscriber == removedSubscriber ? 0 : subscriberData;
    }

    public static int dataOf(ChangeSubscriber<?> subscribers, ChangeSubscriber<?> subscriber, int subscriberData) {
        int n;
        if (subscribers instanceof Multi) {
            Multi multi = (Multi)subscribers;
            n = multi.subscriberDatas.getInt(multi.subscribers.indexOf(subscriber));
        } else {
            n = subscriberData;
        }
        return n;
    }

    public static int dataOfWithoutBounds(ChangeSubscriber<?> subscribers, ChangeSubscriber<?> subscriber, int subscriberData) {
        if (!(subscribers instanceof Multi)) {
            return subscriberData;
        }
        Multi multi = (Multi)subscribers;
        int index = multi.subscribers.indexOf(subscriber);
        return index == -1 ? -1 : multi.subscriberDatas.getInt(index);
    }

    public static boolean containsSubscriber(ChangeSubscriber<ItemStack> subscriber, int subscriberData, ChangeSubscriber<ItemStack> subscriber1, int subscriberData1) {
        if (subscriber instanceof Multi) {
            Multi multi = (Multi)subscriber;
            return multi.indexOf(subscriber1, subscriberData1, true) != -1;
        }
        return subscriber == subscriber1 && subscriberData == subscriberData1;
    }

    public void notify(@Nullable T var1, int var2);

    public void forceUnsubscribe(T var1, int var2);

    public static class Multi<T>
    implements CountChangeSubscriber<T>,
    EnchantmentSubscriber<T> {
        private final ArrayList<ChangeSubscriber<T>> subscribers;
        private final IntArrayList subscriberDatas;
        private static transient /* synthetic */ String tEWowBEZwv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public Multi(ArrayList<ChangeSubscriber<T>> subscribers, IntArrayList subscriberDatas) {
            this.subscribers = subscribers;
            this.subscriberDatas = subscriberDatas;
        }

        @Override
        public void notify(T publisher, int subscriberData) {
            ArrayList<ChangeSubscriber<T>> changeSubscribers = this.subscribers;
            for (int i = 0; i < changeSubscribers.size(); ++i) {
                ChangeSubscriber<T> subscriber = changeSubscribers.get(i);
                subscriber.notify(publisher, this.subscriberDatas.getInt(i));
            }
        }

        @Override
        public void forceUnsubscribe(T publisher, int subscriberData) {
            ArrayList<ChangeSubscriber<T>> changeSubscribers = this.subscribers;
            for (int i = 0; i < changeSubscribers.size(); ++i) {
                ChangeSubscriber<T> subscriber = changeSubscribers.get(i);
                subscriber.forceUnsubscribe(publisher, this.subscriberDatas.getInt(i));
            }
        }

        @Override
        public void notifyCount(T publisher, int subscriberData, int newCount) {
            ArrayList<ChangeSubscriber<T>> changeSubscribers = this.subscribers;
            for (int i = 0; i < changeSubscribers.size(); ++i) {
                ChangeSubscriber<T> subscriber = changeSubscribers.get(i);
                if (!(subscriber instanceof CountChangeSubscriber)) continue;
                CountChangeSubscriber countChangeSubscriber = (CountChangeSubscriber)subscriber;
                countChangeSubscriber.notifyCount(publisher, this.subscriberDatas.getInt(i), newCount);
            }
        }

        int indexOf(ChangeSubscriber<T> subscriber, int subscriberData, boolean matchData) {
            if (!matchData) {
                return this.subscribers.indexOf(subscriber);
            }
            for (int i = 0; i < this.subscribers.size(); ++i) {
                if (this.subscribers.get(i) != subscriber || this.subscriberDatas.getInt(i) != subscriberData) continue;
                return i;
            }
            return -1;
        }

        @Override
        public void notifyAfterEnchantmentChange(T publisher, int subscriberData) {
            ArrayList<ChangeSubscriber<T>> changeSubscribers = this.subscribers;
            for (int i = 0; i < changeSubscribers.size(); ++i) {
                ChangeSubscriber<T> subscriber = changeSubscribers.get(i);
                if (!(subscriber instanceof EnchantmentSubscriber)) continue;
                EnchantmentSubscriber enchantmentSubscriber = (EnchantmentSubscriber)subscriber;
                enchantmentSubscriber.notifyAfterEnchantmentChange(publisher, this.subscriberDatas.getInt(i));
            }
        }
    }

    public static interface EnchantmentSubscriber<T>
    extends ChangeSubscriber<T> {
        public void notifyAfterEnchantmentChange(T var1, int var2);
    }

    public static interface CountChangeSubscriber<T>
    extends ChangeSubscriber<T> {
        public void notifyCount(T var1, int var2, int var3);
    }
}

