// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.ListIterator;
import java.util.Objects;
import java.util.List;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.function.LongConsumer;
import java.util.RandomAccess;
import java.util.Iterator;
import java.util.Collection;

public abstract class AbstractLongList extends AbstractLongCollection implements LongList, LongStack
{
    protected AbstractLongList() {
    }
    
    protected void ensureIndex(final int index) {
        if (index < 0) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is negative");
        }
        if (index > this.size()) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than list size (" + this.size() + ")");
        }
    }
    
    protected void ensureRestrictedIndex(final int index) {
        if (index < 0) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is negative");
        }
        if (index >= this.size()) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than or equal to list size (" + this.size() + ")");
        }
    }
    
    @Override
    public void add(final int index, final long k) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public boolean add(final long k) {
        this.add(this.size(), k);
        return true;
    }
    
    @Override
    public long removeLong(final int i) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public long set(final int index, final long k) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public boolean addAll(int index, final Collection<? extends Long> c) {
        if (c instanceof LongCollection) {
            return this.addAll(index, (LongCollection)c);
        }
        this.ensureIndex(index);
        final Iterator<? extends Long> i = c.iterator();
        final boolean retVal = i.hasNext();
        while (i.hasNext()) {
            this.add(index++, (long)i.next());
        }
        return retVal;
    }
    
    @Override
    public boolean addAll(final Collection<? extends Long> c) {
        return this.addAll(this.size(), c);
    }
    
    @Override
    public LongListIterator iterator() {
        return this.listIterator();
    }
    
    @Override
    public LongListIterator listIterator() {
        return this.listIterator(0);
    }
    
    @Override
    public LongListIterator listIterator(final int index) {
        this.ensureIndex(index);
        return (LongListIterator)new AbstractLongList.AbstractLongList$1(this, 0, index);
    }
    
    @Override
    public boolean contains(final long k) {
        return this.indexOf(k) >= 0;
    }
    
    @Override
    public int indexOf(final long k) {
        final LongListIterator i = this.listIterator();
        while (i.hasNext()) {
            final long e = i.nextLong();
            if (k == e) {
                return i.previousIndex();
            }
        }
        return -1;
    }
    
    @Override
    public int lastIndexOf(final long k) {
        final LongListIterator i = this.listIterator(this.size());
        while (i.hasPrevious()) {
            final long e = i.previousLong();
            if (k == e) {
                return i.nextIndex();
            }
        }
        return -1;
    }
    
    @Override
    public void size(final int size) {
        int i = this.size();
        if (size > i) {
            while (i++ < size) {
                this.add(0L);
            }
        }
        else {
            while (i-- != size) {
                this.removeLong(i);
            }
        }
    }
    
    @Override
    public LongList subList(final int from, final int to) {
        this.ensureIndex(from);
        this.ensureIndex(to);
        if (from > to) {
            throw new IndexOutOfBoundsException("Start index (" + from + ") is greater than end index (" + to + ")");
        }
        return (LongList)((this instanceof RandomAccess) ? new AbstractLongList.LongRandomAccessSubList((LongList)this, from, to) : new AbstractLongList.LongSubList((LongList)this, from, to));
    }
    
    @Override
    public void forEach(final LongConsumer action) {
        if (this instanceof RandomAccess) {
            for (int i = 0, max = this.size(); i < max; ++i) {
                action.accept(this.getLong(i));
            }
        }
        else {
            super.forEach(action);
        }
    }
    
    @Override
    public void removeElements(final int from, final int to) {
        this.ensureIndex(to);
        final LongListIterator i = this.listIterator(from);
        int n = to - from;
        if (n < 0) {
            throw new IllegalArgumentException("Start index (" + from + ") is greater than end index (" + to + ")");
        }
        while (n-- != 0) {
            i.nextLong();
            i.remove();
        }
    }
    
    @Override
    public void addElements(int index, final long[] a, int offset, int length) {
        this.ensureIndex(index);
        LongArrays.ensureOffsetLength(a, offset, length);
        if (this instanceof RandomAccess) {
            while (length-- != 0) {
                this.add(index++, a[offset++]);
            }
        }
        else {
            final LongListIterator iter = this.listIterator(index);
            while (length-- != 0) {
                iter.add(a[offset++]);
            }
        }
    }
    
    @Override
    public void addElements(final int index, final long[] a) {
        this.addElements(index, a, 0, a.length);
    }
    
    @Override
    public void getElements(final int from, final long[] a, int offset, int length) {
        this.ensureIndex(from);
        LongArrays.ensureOffsetLength(a, offset, length);
        if (from + length > this.size()) {
            throw new IndexOutOfBoundsException("End index (" + (from + length) + ") is greater than list size (" + this.size() + ")");
        }
        if (this instanceof RandomAccess) {
            int current = from;
            while (length-- != 0) {
                a[offset++] = this.getLong(current++);
            }
        }
        else {
            final LongListIterator i = this.listIterator(from);
            while (length-- != 0) {
                a[offset++] = i.nextLong();
            }
        }
    }
    
    @Override
    public void setElements(final int index, final long[] a, final int offset, final int length) {
        this.ensureIndex(index);
        LongArrays.ensureOffsetLength(a, offset, length);
        if (index + length > this.size()) {
            throw new IndexOutOfBoundsException("End index (" + (index + length) + ") is greater than list size (" + this.size() + ")");
        }
        if (this instanceof RandomAccess) {
            for (int i = 0; i < length; ++i) {
                this.set(i + index, a[i + offset]);
            }
        }
        else {
            final LongListIterator iter = this.listIterator(index);
            int j = 0;
            while (j < length) {
                iter.nextLong();
                iter.set(a[offset + j++]);
            }
        }
    }
    
    @Override
    public void clear() {
        this.removeElements(0, this.size());
    }
    
    @Override
    public int hashCode() {
        final LongIterator i = this.iterator();
        int h = 1;
        int s = this.size();
        while (s-- != 0) {
            final long k = i.nextLong();
            h = 31 * h + HashCommon.long2int(k);
        }
        return h;
    }
    
    @Override
    public boolean equals(final Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof List)) {
            return false;
        }
        final List<?> l = (List<?>)o;
        int s = this.size();
        if (s != l.size()) {
            return false;
        }
        if (l instanceof LongList) {
            final LongListIterator i1 = this.listIterator();
            final LongListIterator i2 = ((LongList)l).listIterator();
            while (s-- != 0) {
                if (i1.nextLong() != i2.nextLong()) {
                    return false;
                }
            }
            return true;
        }
        final ListIterator<?> i3 = this.listIterator();
        final ListIterator<?> i4 = l.listIterator();
        while (s-- != 0) {
            if (!Objects.equals(i3.next(), i4.next())) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public int compareTo(final List<? extends Long> l) {
        if (l == this) {
            return 0;
        }
        if (l instanceof LongList) {
            final LongListIterator i1 = this.listIterator();
            final LongListIterator i2 = ((LongList)l).listIterator();
            while (i1.hasNext() && i2.hasNext()) {
                final long e1 = i1.nextLong();
                final long e2 = i2.nextLong();
                final int r;
                if ((r = Long.compare(e1, e2)) != 0) {
                    return r;
                }
            }
            return i2.hasNext() ? -1 : (i1.hasNext() ? 1 : 0);
        }
        final ListIterator<? extends Long> i3 = this.listIterator();
        final ListIterator<? extends Long> i4 = l.listIterator();
        while (i3.hasNext() && i4.hasNext()) {
            final int r;
            if ((r = ((Comparable)i3.next()).compareTo(i4.next())) != 0) {
                return r;
            }
        }
        return i4.hasNext() ? -1 : (i3.hasNext() ? 1 : 0);
    }
    
    @Override
    public void push(final long o) {
        this.add(o);
    }
    
    @Override
    public long popLong() {
        if (this.isEmpty()) {
            throw new NoSuchElementException();
        }
        return this.removeLong(this.size() - 1);
    }
    
    @Override
    public long topLong() {
        if (this.isEmpty()) {
            throw new NoSuchElementException();
        }
        return this.getLong(this.size() - 1);
    }
    
    @Override
    public long peekLong(final int i) {
        return this.getLong(this.size() - 1 - i);
    }
    
    @Override
    public boolean rem(final long k) {
        final int index = this.indexOf(k);
        if (index == -1) {
            return false;
        }
        this.removeLong(index);
        return true;
    }
    
    @Override
    public long[] toLongArray() {
        final int size = this.size();
        if (size == 0) {
            return LongArrays.EMPTY_ARRAY;
        }
        final long[] ret = new long[size];
        this.getElements(0, ret, 0, size);
        return ret;
    }
    
    @Override
    public long[] toArray(long[] a) {
        final int size = this.size();
        if (a.length < size) {
            a = Arrays.copyOf(a, size);
        }
        this.getElements(0, a, 0, size);
        return a;
    }
    
    @Override
    public boolean addAll(int index, final LongCollection c) {
        this.ensureIndex(index);
        final LongIterator i = c.iterator();
        final boolean retVal = i.hasNext();
        while (i.hasNext()) {
            this.add(index++, i.nextLong());
        }
        return retVal;
    }
    
    @Override
    public boolean addAll(final LongCollection c) {
        return this.addAll(this.size(), c);
    }
    
    @Override
    public final void replaceAll(final LongUnaryOperator operator) {
        this.replaceAll((java.util.function.LongUnaryOperator)operator);
    }
    
    @Override
    public String toString() {
        final StringBuilder s = new StringBuilder();
        final LongIterator i = this.iterator();
        int n = this.size();
        boolean first = true;
        s.append("[");
        while (n-- != 0) {
            if (first) {
                first = false;
            }
            else {
                s.append(", ");
            }
            final long k = i.nextLong();
            s.append(String.valueOf(k));
        }
        s.append("]");
        return s.toString();
    }
}
