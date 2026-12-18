// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.list;

import java.util.NoSuchElementException;
import java.util.Iterator;
import java.util.Arrays;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.world.entity.Entity;

public final class EntityList implements Iterable<Entity>
{
    private final Int2IntOpenHashMap entityToIndex;
    private static final Entity[] EMPTY_LIST;
    private Entity[] entities;
    private int count;
    
    public EntityList() {
        (this.entityToIndex = new Int2IntOpenHashMap(2, 0.8f)).defaultReturnValue(Integer.MIN_VALUE);
        this.entities = EntityList.EMPTY_LIST;
    }
    
    public int size() {
        return this.count;
    }
    
    public boolean contains(final Entity entity) {
        return this.entityToIndex.containsKey(entity.getId());
    }
    
    public boolean remove(final Entity entity) {
        final int index = this.entityToIndex.remove(entity.getId());
        if (index == Integer.MIN_VALUE) {
            return false;
        }
        final int count = this.count - 1;
        this.count = count;
        final int endIndex = count;
        if (index != endIndex) {
            final Entity end = this.entities[endIndex];
            this.entities[index] = end;
            this.entityToIndex.put(end.getId(), index);
        }
        this.entities[endIndex] = null;
        return true;
    }
    
    public boolean add(final Entity entity) {
        final int count = this.count;
        final int currIndex = this.entityToIndex.putIfAbsent(entity.getId(), count);
        if (currIndex != Integer.MIN_VALUE) {
            return false;
        }
        Entity[] list = this.entities;
        if (list.length == count) {
            final Entity[] entities = Arrays.copyOf(list, (int)Math.max(4L, count * 2L));
            this.entities = entities;
            list = entities;
        }
        list[count] = entity;
        this.count = count + 1;
        return true;
    }
    
    public Entity getChecked(final int index) {
        if (index < 0 || index >= this.count) {
            throw new IndexOutOfBoundsException("Index: " + index + " is out of bounds, size: " + this.count);
        }
        return this.entities[index];
    }
    
    public Entity getUnchecked(final int index) {
        return this.entities[index];
    }
    
    public Entity[] getRawData() {
        return this.entities;
    }
    
    public void clear() {
        this.entityToIndex.clear();
        Arrays.fill(this.entities, 0, this.count, null);
        this.count = 0;
    }
    
    @Override
    public Iterator<Entity> iterator() {
        return new Iterator<Entity>() {
            private Entity lastRet;
            private int current;
            
            @Override
            public boolean hasNext() {
                return this.current < EntityList.this.count;
            }
            
            @Override
            public Entity next() {
                if (this.current >= EntityList.this.count) {
                    throw new NoSuchElementException();
                }
                return this.lastRet = EntityList.this.entities[this.current++];
            }
            
            @Override
            public void remove() {
                final Entity lastRet = this.lastRet;
                if (lastRet == null) {
                    throw new IllegalStateException();
                }
                this.lastRet = null;
                EntityList.this.remove(lastRet);
                --this.current;
            }
        };
    }
    
    static {
        EMPTY_LIST = new Entity[0];
    }
}
