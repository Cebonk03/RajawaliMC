// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import java.util.Objects;
import java.util.List;
import java.util.Arrays;
import java.util.Iterator;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.io.IOException;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public class Joiner
{
    private final String separator;
    
    public static Joiner on(final String separator) {
        return new Joiner(separator);
    }
    
    public static Joiner on(final char separator) {
        return new Joiner(String.valueOf(separator));
    }
    
    private Joiner(final String separator) {
        this.separator = Preconditions.checkNotNull(separator);
    }
    
    private Joiner(final Joiner prototype) {
        this.separator = prototype.separator;
    }
    
    @CanIgnoreReturnValue
    public <A extends Appendable> A appendTo(final A appendable, final Iterable<?> parts) throws IOException {
        return this.appendTo(appendable, parts.iterator());
    }
    
    @CanIgnoreReturnValue
    public <A extends Appendable> A appendTo(final A appendable, final Iterator<?> parts) throws IOException {
        Preconditions.checkNotNull(appendable);
        if (parts.hasNext()) {
            appendable.append(this.toString(parts.next()));
            while (parts.hasNext()) {
                appendable.append(this.separator);
                appendable.append(this.toString(parts.next()));
            }
        }
        return appendable;
    }
    
    @CanIgnoreReturnValue
    public final <A extends Appendable> A appendTo(final A appendable, final Object[] parts) throws IOException {
        final List<?> partsList = Arrays.asList((Object[])parts);
        return this.appendTo(appendable, partsList);
    }
    
    @CanIgnoreReturnValue
    public final <A extends Appendable> A appendTo(final A appendable, final Object first, final Object second, final Object... rest) throws IOException {
        return this.appendTo(appendable, iterable(first, second, rest));
    }
    
    @CanIgnoreReturnValue
    public final StringBuilder appendTo(final StringBuilder builder, final Iterable<?> parts) {
        return this.appendTo(builder, parts.iterator());
    }
    
    @CanIgnoreReturnValue
    public final StringBuilder appendTo(final StringBuilder builder, final Iterator<?> parts) {
        try {
            this.appendTo(builder, parts);
        }
        catch (final IOException impossible) {
            throw new AssertionError((Object)impossible);
        }
        return builder;
    }
    
    @CanIgnoreReturnValue
    public final StringBuilder appendTo(final StringBuilder builder, final Object[] parts) {
        final List<?> partsList = Arrays.asList((Object[])parts);
        return this.appendTo(builder, (Iterable<?>)partsList);
    }
    
    @CanIgnoreReturnValue
    public final StringBuilder appendTo(final StringBuilder builder, final Object first, final Object second, final Object... rest) {
        return this.appendTo(builder, (Iterable<?>)iterable(first, second, rest));
    }
    
    public String join(final Iterable<?> parts) {
        if (!(parts instanceof List)) {
            return this.join(parts.iterator());
        }
        final int size = ((List)parts).size();
        if (size == 0) {
            return "";
        }
        CharSequence[] toJoin = new CharSequence[size];
        int i = 0;
        for (final Object part : parts) {
            if (i == toJoin.length) {
                toJoin = Arrays.copyOf(toJoin, expandedCapacity(toJoin.length, toJoin.length + 1));
            }
            toJoin[i++] = this.toString(part);
        }
        if (i != toJoin.length) {
            toJoin = Arrays.copyOf(toJoin, i);
        }
        return String.join(this.separator, toJoin);
    }
    
    public final String join(final Iterator<?> parts) {
        return this.appendTo(new StringBuilder(), parts).toString();
    }
    
    public final String join(final Object[] parts) {
        final List<?> partsList = Arrays.asList((Object[])parts);
        return this.join(partsList);
    }
    
    public final String join(final Object first, final Object second, final Object... rest) {
        return this.join(iterable(first, second, rest));
    }
    
    public Joiner useForNull(final String nullText) {
        Preconditions.checkNotNull(nullText);
        return new Joiner(this) {
            @Override
            CharSequence toString(final Object part) {
                return (part == null) ? nullText : Joiner.this.toString(part);
            }
            
            @Override
            public Joiner useForNull(final String nullText) {
                throw new UnsupportedOperationException("already specified useForNull");
            }
            
            @Override
            public Joiner skipNulls() {
                throw new UnsupportedOperationException("already specified useForNull");
            }
        };
    }
    
    public Joiner skipNulls() {
        return new Joiner(this) {
            @Override
            public String join(final Iterable<?> parts) {
                return this.join(parts.iterator());
            }
            
            @Override
            public <A extends Appendable> A appendTo(final A appendable, final Iterator<?> parts) throws IOException {
                Preconditions.checkNotNull(appendable, (Object)"appendable");
                Preconditions.checkNotNull(parts, (Object)"parts");
                while (parts.hasNext()) {
                    final Object part = parts.next();
                    if (part != null) {
                        appendable.append(Joiner.this.toString(part));
                        break;
                    }
                }
                while (parts.hasNext()) {
                    final Object part = parts.next();
                    if (part != null) {
                        appendable.append(Joiner.this.separator);
                        appendable.append(Joiner.this.toString(part));
                    }
                }
                return appendable;
            }
            
            @Override
            public Joiner useForNull(final String nullText) {
                throw new UnsupportedOperationException("already specified skipNulls");
            }
            
            @Override
            public Joiner.MapJoiner withKeyValueSeparator(final String kvs) {
                throw new UnsupportedOperationException("can't use .skipNulls() with maps");
            }
        };
    }
    
    public Joiner.MapJoiner withKeyValueSeparator(final char keyValueSeparator) {
        return this.withKeyValueSeparator(String.valueOf(keyValueSeparator));
    }
    
    public Joiner.MapJoiner withKeyValueSeparator(final String keyValueSeparator) {
        return new Joiner.MapJoiner(this, keyValueSeparator, (Joiner$1)null);
    }
    
    CharSequence toString(final Object part) {
        Objects.requireNonNull(part);
        return (part instanceof CharSequence) ? ((CharSequence)part) : part.toString();
    }
    
    private static Iterable<Object> iterable(final Object first, final Object second, final Object[] rest) {
        Preconditions.checkNotNull(rest);
        return (Iterable<Object>)new Joiner.Joiner$3(rest, first, second);
    }
    
    private static int expandedCapacity(final int oldCapacity, final int minCapacity) {
        if (minCapacity < 0) {
            throw new IllegalArgumentException("cannot store more than Integer.MAX_VALUE elements");
        }
        if (minCapacity <= oldCapacity) {
            return oldCapacity;
        }
        int newCapacity = oldCapacity + (oldCapacity >> 1) + 1;
        if (newCapacity < minCapacity) {
            newCapacity = Integer.highestOneBit(minCapacity - 1) << 1;
        }
        if (newCapacity < 0) {
            newCapacity = Integer.MAX_VALUE;
        }
        return newCapacity;
    }
}
