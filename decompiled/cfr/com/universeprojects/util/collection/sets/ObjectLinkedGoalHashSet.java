/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.collection.sets;

import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.AbstractSet;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import org.jetbrains.annotations.NotNull;

public final class ObjectLinkedGoalHashSet
extends AbstractSet<WrappedGoal> {
    private static final WrappedGoal[] EMPTY_ARRAY = new WrappedGoal[0];
    public WrappedGoal[] a = EMPTY_ARRAY;
    public int size;
    private static final int DEFAULT_CAPACITY = 4;
    private static transient /* synthetic */ String QAXeVpcSEI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public int size() {
        return this.size;
    }

    @Override
    public void clear() {
        Arrays.fill(this.a, 0, this.size, null);
        this.size = 0;
    }

    @Override
    public boolean isEmpty() {
        return this.size == 0;
    }

    @Override
    public boolean add(WrappedGoal goal) {
        Objects.requireNonNull(goal);
        if (this.size == this.a.length) {
            this.grow();
        }
        int priority = goal.getPriority();
        int left = 0;
        int right = this.size;
        while (left < right) {
            int mid = left + right >>> 1;
            if (this.a[mid].getPriority() < priority) {
                left = mid + 1;
                continue;
            }
            right = mid;
        }
        for (int gap = left; gap < this.size && this.a[gap].getPriority() == priority; ++gap) {
            if (this.a[gap] != goal) continue;
            return false;
        }
        if (left < this.size) {
            System.arraycopy(this.a, left, this.a, left + 1, this.size - left);
        }
        this.a[left] = goal;
        ++this.size;
        return true;
    }

    @Override
    public boolean remove(Object obj) {
        if (!(obj instanceof WrappedGoal)) {
            return false;
        }
        WrappedGoal goal = (WrappedGoal)obj;
        int priority = goal.getPriority();
        int left = 0;
        int right = this.size;
        while (left < right) {
            int mid = left + right >>> 1;
            if (this.a[mid].getPriority() < priority) {
                left = mid + 1;
                continue;
            }
            right = mid;
        }
        int gap = -1;
        for (int i = left; i < this.size && this.a[i].getPriority() == priority; ++i) {
            if (this.a[i] != goal) continue;
            gap = i;
            break;
        }
        if (gap == -1) {
            return false;
        }
        if (gap < this.size - 1) {
            System.arraycopy(this.a, gap + 1, this.a, gap, this.size - gap - 1);
        }
        --this.size;
        this.a[this.size] = null;
        return true;
    }

    @Override
    public boolean removeIf(@NotNull Predicate<? super WrappedGoal> filter) {
        Objects.requireNonNull(filter);
        boolean removed = false;
        for (int i = this.size - 1; i >= 0; --i) {
            WrappedGoal e = this.a[i];
            if (!filter.test(e)) continue;
            if (i < this.size - 1) {
                System.arraycopy(this.a, i + 1, this.a, i, this.size - i - 1);
            }
            --this.size;
            this.a[this.size] = null;
            removed = true;
        }
        return removed;
    }

    @Override
    public boolean contains(Object obj) {
        if (!(obj instanceof WrappedGoal)) {
            return false;
        }
        WrappedGoal goal = (WrappedGoal)obj;
        int priority = goal.getPriority();
        int left = 0;
        int right = this.size;
        while (left < right) {
            int mid = left + right >>> 1;
            if (this.a[mid].getPriority() < priority) {
                left = mid + 1;
                continue;
            }
            right = mid;
        }
        for (int i = left; i < this.size && this.a[i].getPriority() == priority; ++i) {
            if (this.a[i] != goal) continue;
            return true;
        }
        return false;
    }

    private void grow() {
        int capacity = this.a.length == 0 ? 4 : this.a.length + (this.a.length >> 1);
        WrappedGoal[] newArray = new WrappedGoal[capacity];
        System.arraycopy(this.a, 0, newArray, 0, this.size);
        this.a = newArray;
    }

    @Override
    @NotNull
    public ObjectListIterator<WrappedGoal> iterator() {
        return new ObjectListIterator<WrappedGoal>(){
            private int cursor = 0;
            private int last = -1;
            private static transient /* synthetic */ String LSDbwzEzqy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public boolean hasNext() {
                return this.cursor < ObjectLinkedGoalHashSet.this.size;
            }

            @Override
            public WrappedGoal next() {
                if (!this.hasNext()) {
                    throw new NoSuchElementException();
                }
                this.last = this.cursor;
                return ObjectLinkedGoalHashSet.this.a[this.cursor++];
            }

            @Override
            public boolean hasPrevious() {
                return this.cursor > 0;
            }

            @Override
            public WrappedGoal previous() {
                if (!this.hasPrevious()) {
                    throw new NoSuchElementException();
                }
                this.last = --this.cursor;
                return ObjectLinkedGoalHashSet.this.a[this.cursor];
            }

            @Override
            public int nextIndex() {
                return this.cursor;
            }

            @Override
            public int previousIndex() {
                return this.cursor - 1;
            }

            @Override
            public void remove() {
                if (this.last == -1) {
                    throw new IllegalStateException();
                }
                System.arraycopy(ObjectLinkedGoalHashSet.this.a, this.last + 1, ObjectLinkedGoalHashSet.this.a, this.last, ObjectLinkedGoalHashSet.this.size - this.last - 1);
                --ObjectLinkedGoalHashSet.this.size;
                ObjectLinkedGoalHashSet.this.a[ObjectLinkedGoalHashSet.this.size] = null;
                if (this.cursor > this.last) {
                    --this.cursor;
                }
                this.last = -1;
            }

            @Override
            public void set(WrappedGoal e) {
                if (this.last == -1) {
                    throw new IllegalStateException();
                }
                Objects.requireNonNull(e);
                ObjectLinkedGoalHashSet.this.a[this.last] = e;
            }

            @Override
            public void add(WrappedGoal e) {
                Objects.requireNonNull(e);
                if (ObjectLinkedGoalHashSet.this.size == ObjectLinkedGoalHashSet.this.a.length) {
                    ObjectLinkedGoalHashSet.this.grow();
                }
                System.arraycopy(ObjectLinkedGoalHashSet.this.a, this.cursor, ObjectLinkedGoalHashSet.this.a, this.cursor + 1, ObjectLinkedGoalHashSet.this.size - this.cursor);
                ObjectLinkedGoalHashSet.this.a[this.cursor++] = e;
                ++ObjectLinkedGoalHashSet.this.size;
                this.last = -1;
            }
        };
    }

    @Override
    public int hashCode() {
        int result = 0;
        int j = this.size;
        for (int i = 0; i < j; ++i) {
            WrappedGoal e = this.a[i];
            result += e == null ? 0 : e.hashCode();
        }
        return result;
    }

    public WrappedGoal[] elements() {
        return this.a;
    }
}

