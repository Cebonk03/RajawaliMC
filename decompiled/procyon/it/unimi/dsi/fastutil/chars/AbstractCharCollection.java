// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.chars;

import java.util.Iterator;
import java.util.Collection;
import java.util.Arrays;
import java.util.AbstractCollection;

public abstract class AbstractCharCollection extends AbstractCollection<Character> implements CharCollection
{
    protected AbstractCharCollection() {
    }
    
    @Override
    public abstract CharIterator iterator();
    
    @Override
    public boolean add(final char k) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public boolean contains(final char k) {
        final CharIterator iterator = this.iterator();
        while (iterator.hasNext()) {
            if (k == iterator.nextChar()) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean rem(final char k) {
        final CharIterator iterator = this.iterator();
        while (iterator.hasNext()) {
            if (k == iterator.nextChar()) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }
    
    @Deprecated
    @Override
    public boolean add(final Character key) {
        return super.add(key);
    }
    
    @Deprecated
    @Override
    public boolean contains(final Object key) {
        return super.contains(key);
    }
    
    @Deprecated
    @Override
    public boolean remove(final Object key) {
        return super.remove(key);
    }
    
    @Override
    public char[] toArray(char[] a) {
        final int size = this.size();
        if (a == null) {
            a = new char[size];
        }
        else if (a.length < size) {
            a = Arrays.copyOf(a, size);
        }
        CharIterators.unwrap(this.iterator(), a);
        return a;
    }
    
    @Override
    public char[] toCharArray() {
        final int size = this.size();
        if (size == 0) {
            return CharArrays.EMPTY_ARRAY;
        }
        final char[] a = new char[size];
        CharIterators.unwrap(this.iterator(), a);
        return a;
    }
    
    @Deprecated
    @Override
    public char[] toCharArray(final char[] a) {
        return this.toArray(a);
    }
    
    @Override
    public boolean addAll(final CharCollection c) {
        boolean retVal = false;
        final CharIterator i = c.iterator();
        while (i.hasNext()) {
            if (this.add(i.nextChar())) {
                retVal = true;
            }
        }
        return retVal;
    }
    
    @Override
    public boolean addAll(final Collection<? extends Character> c) {
        if (c instanceof CharCollection) {
            return this.addAll((CharCollection)c);
        }
        return super.addAll(c);
    }
    
    @Override
    public boolean containsAll(final CharCollection c) {
        final CharIterator i = c.iterator();
        while (i.hasNext()) {
            if (!this.contains(i.nextChar())) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public boolean containsAll(final Collection<?> c) {
        if (c instanceof CharCollection) {
            return this.containsAll((CharCollection)c);
        }
        return super.containsAll(c);
    }
    
    @Override
    public boolean removeAll(final CharCollection c) {
        boolean retVal = false;
        final CharIterator i = c.iterator();
        while (i.hasNext()) {
            if (this.rem(i.nextChar())) {
                retVal = true;
            }
        }
        return retVal;
    }
    
    @Override
    public boolean removeAll(final Collection<?> c) {
        if (c instanceof CharCollection) {
            return this.removeAll((CharCollection)c);
        }
        return super.removeAll(c);
    }
    
    @Override
    public boolean retainAll(final CharCollection c) {
        boolean retVal = false;
        final CharIterator i = this.iterator();
        while (i.hasNext()) {
            if (!c.contains(i.nextChar())) {
                i.remove();
                retVal = true;
            }
        }
        return retVal;
    }
    
    @Override
    public boolean retainAll(final Collection<?> c) {
        if (c instanceof CharCollection) {
            return this.retainAll((CharCollection)c);
        }
        return super.retainAll(c);
    }
    
    @Override
    public String toString() {
        final StringBuilder s = new StringBuilder();
        final CharIterator i = this.iterator();
        int n = this.size();
        boolean first = true;
        s.append("{");
        while (n-- != 0) {
            if (first) {
                first = false;
            }
            else {
                s.append(", ");
            }
            final char k = i.nextChar();
            s.append(String.valueOf(k));
        }
        s.append("}");
        return s.toString();
    }
}
