// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.sets;

import java.util.Iterator;
import java.util.NoSuchElementException;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import org.jetbrains.annotations.NotNull;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.Arrays;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import java.util.AbstractSet;

public final class ObjectLinkedGoalHashSet extends AbstractSet<WrappedGoal>
{
    private static final WrappedGoal[] EMPTY_ARRAY;
    public WrappedGoal[] a;
    public int size;
    private static final int DEFAULT_CAPACITY = 4;
    
    public ObjectLinkedGoalHashSet() {
        this.a = ObjectLinkedGoalHashSet.EMPTY_ARRAY;
    }
    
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
    public boolean add(final WrappedGoal goal) {
        Objects.requireNonNull(goal);
        if (this.size == this.a.length) {
            this.grow();
        }
        final int priority = goal.getPriority();
        int left = 0;
        int right = this.size;
        while (left < right) {
            final int mid = left + right >>> 1;
            if (this.a[mid].getPriority() < priority) {
                left = mid + 1;
            }
            else {
                right = mid;
            }
        }
        for (int gap = left; gap < this.size && this.a[gap].getPriority() == priority; ++gap) {
            if (this.a[gap] == goal) {
                return false;
            }
        }
        if (left < this.size) {
            System.arraycopy(this.a, left, this.a, left + 1, this.size - left);
        }
        this.a[left] = goal;
        ++this.size;
        return true;
    }
    
    @Override
    public boolean remove(final Object obj) {
        if (!(obj instanceof WrappedGoal)) {
            return false;
        }
        final WrappedGoal goal = (WrappedGoal)obj;
        final int priority = goal.getPriority();
        int left = 0;
        int right = this.size;
        while (left < right) {
            final int mid = left + right >>> 1;
            if (this.a[mid].getPriority() < priority) {
                left = mid + 1;
            }
            else {
                right = mid;
            }
        }
        int gap = -1;
        for (int i = left; i < this.size && this.a[i].getPriority() == priority; ++i) {
            if (this.a[i] == goal) {
                gap = i;
                break;
            }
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
    public boolean removeIf(@NotNull final Predicate<? super WrappedGoal> filter) {
        Objects.requireNonNull(filter);
        boolean removed = false;
        for (int i = this.size - 1; i >= 0; --i) {
            final WrappedGoal e = this.a[i];
            if (filter.test(e)) {
                if (i < this.size - 1) {
                    System.arraycopy(this.a, i + 1, this.a, i, this.size - i - 1);
                }
                --this.size;
                this.a[this.size] = null;
                removed = true;
            }
        }
        return removed;
    }
    
    @Override
    public boolean contains(final Object obj) {
        if (obj instanceof final WrappedGoal goal) {
            final int priority = goal.getPriority();
            int left = 0;
            int right = this.size;
            while (left < right) {
                final int mid = left + right >>> 1;
                if (this.a[mid].getPriority() < priority) {
                    left = mid + 1;
                }
                else {
                    right = mid;
                }
            }
            for (int i = left; i < this.size && this.a[i].getPriority() == priority; ++i) {
                if (this.a[i] == goal) {
                    return true;
                }
            }
            return false;
        }
        return false;
    }
    
    private void grow() {
        final int capacity = (this.a.length == 0) ? 4 : (this.a.length + (this.a.length >> 1));
        final WrappedGoal[] newArray = new WrappedGoal[capacity];
        System.arraycopy(this.a, 0, newArray, 0, this.size);
        this.a = newArray;
    }
    
    @NotNull
    @Override
    public ObjectListIterator<WrappedGoal> iterator() {
        return new ObjectListIterator<WrappedGoal>() {
            private int cursor = 0;
            private int last = -1;
            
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
                final int n = this.cursor - 1;
                this.cursor = n;
                this.last = n;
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
                final ObjectLinkedGoalHashSet this$0 = ObjectLinkedGoalHashSet.this;
                --this$0.size;
                ObjectLinkedGoalHashSet.this.a[ObjectLinkedGoalHashSet.this.size] = null;
                if (this.cursor > this.last) {
                    --this.cursor;
                }
                this.last = -1;
            }
            
            @Override
            public void set(final WrappedGoal e) {
                if (this.last == -1) {
                    throw new IllegalStateException();
                }
                Objects.requireNonNull(e);
                ObjectLinkedGoalHashSet.this.a[this.last] = e;
            }
            
            @Override
            public void add(final WrappedGoal e) {
                Objects.requireNonNull(e);
                if (ObjectLinkedGoalHashSet.this.size == ObjectLinkedGoalHashSet.this.a.length) {
                    ObjectLinkedGoalHashSet.this.grow();
                }
                System.arraycopy(ObjectLinkedGoalHashSet.this.a, this.cursor, ObjectLinkedGoalHashSet.this.a, this.cursor + 1, ObjectLinkedGoalHashSet.this.size - this.cursor);
                ObjectLinkedGoalHashSet.this.a[this.cursor++] = e;
                final ObjectLinkedGoalHashSet this$0 = ObjectLinkedGoalHashSet.this;
                ++this$0.size;
                this.last = -1;
            }
        };
    }
    
    @Override
    public int hashCode() {
        int result = 0;
        for (int i = 0, j = this.size; i < j; ++i) {
            final WrappedGoal e = this.a[i];
            result += ((e == null) ? 0 : e.hashCode());
        }
        return result;
    }
    
    public WrappedGoal[] elements() {
        return this.a;
    }
    
    static {
        EMPTY_ARRAY = new WrappedGoal[0];
    }
}
