// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.util.stream.StreamSupport;
import java.util.stream.Stream;
import java.util.NoSuchElementException;
import java.util.Iterator;

public sealed interface CollectionTag extends Iterable<Tag>, Tag permits ListTag, ByteArrayTag, IntArrayTag, LongArrayTag
{
    void clear();
    
    boolean setTag(final int p0, final Tag p1);
    
    boolean addTag(final int p0, final Tag p1);
    
    Tag remove(final int p0);
    
    Tag get(final int p0);
    
    int size();
    
    default boolean isEmpty() {
        return this.size() == 0;
    }
    
    default Iterator<Tag> iterator() {
        return new Iterator<Tag>() {
            private int index;
            
            @Override
            public boolean hasNext() {
                return this.index < CollectionTag.this.size();
            }
            
            @Override
            public Tag next() {
                if (!this.hasNext()) {
                    throw new NoSuchElementException();
                }
                return CollectionTag.this.get(this.index++);
            }
        };
    }
    
    default Stream<Tag> stream() {
        return StreamSupport.stream(this.spliterator(), false);
    }
}
