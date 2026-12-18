// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.maps;

import java.util.NoSuchElementException;
import java.util.AbstractCollection;
import java.util.Iterator;
import java.util.AbstractSet;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.AbstractMap;

public final class HeightmapEnum extends AbstractMap<Heightmap.Types, Heightmap>
{
    private static final Heightmap.Types[] KEY_UNIVERSE;
    private static final int KEY_UNIVERSE_LENGTH;
    private final Heightmap[] heightmaps;
    private int size;
    private Set<Heightmap.Types> keySet;
    private Set<Map.Entry<Heightmap.Types, Heightmap>> entrySet;
    private Collection<Heightmap> values;
    
    public HeightmapEnum() {
        this.heightmaps = new Heightmap[HeightmapEnum.KEY_UNIVERSE_LENGTH];
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    @Override
    public boolean containsValue(final Object value) {
        for (final Heightmap heightmap : this.heightmaps) {
            if (value.equals(heightmap)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean containsKey(final Object key) {
        return this.heightmaps[((Enum)key).ordinal()] != null;
    }
    
    private boolean containsMapping(final Object key, final Object value) {
        return value.equals(this.heightmaps[((Enum)key).ordinal()]);
    }
    
    @Override
    public Heightmap get(final Object key) {
        return this.heightmaps[((Enum)key).ordinal()];
    }
    
    @Override
    public Heightmap put(final Heightmap.Types key, final Heightmap value) {
        final int index = key.ordinal();
        final Heightmap oldValue = this.heightmaps[index];
        this.heightmaps[index] = value;
        if (oldValue == null) {
            ++this.size;
        }
        return oldValue;
    }
    
    @Override
    public Heightmap remove(final Object key) {
        final int index = ((Enum)key).ordinal();
        final Heightmap oldValue = this.heightmaps[index];
        this.heightmaps[index] = null;
        if (oldValue != null) {
            --this.size;
        }
        return oldValue;
    }
    
    private boolean removeMapping(final Object key, final Object value) {
        final int index = ((Enum)key).ordinal();
        if (value.equals(this.heightmaps[index])) {
            this.heightmaps[index] = null;
            --this.size;
            return true;
        }
        return false;
    }
    
    @Override
    public void putAll(final Map<? extends Heightmap.Types, ? extends Heightmap> map) {
        if (map instanceof final HeightmapEnum other) {
            for (int itr = 0; itr < HeightmapEnum.KEY_UNIVERSE_LENGTH; ++itr) {
                final Heightmap value = other.heightmaps[itr];
                if (value != null) {
                    if (this.heightmaps[itr] == null) {
                        ++this.size;
                    }
                    this.heightmaps[itr] = value;
                }
            }
        }
        else {
            super.putAll(map);
        }
    }
    
    @Override
    public void clear() {
        Arrays.fill(this.heightmaps, null);
        this.size = 0;
    }
    
    @NotNull
    @Override
    public Set<Heightmap.Types> keySet() {
        if (this.keySet == null) {
            this.keySet = new KeySet();
        }
        return this.keySet;
    }
    
    @NotNull
    @Override
    public Collection<Heightmap> values() {
        if (this.values == null) {
            this.values = new Values();
        }
        return this.values;
    }
    
    @NotNull
    @Override
    public Set<Map.Entry<Heightmap.Types, Heightmap>> entrySet() {
        if (this.entrySet == null) {
            this.entrySet = new EntrySet();
        }
        return this.entrySet;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof final HeightmapEnum other) {
            if (this.size != other.size) {
                return false;
            }
            for (int itr = 0; itr < HeightmapEnum.KEY_UNIVERSE_LENGTH; ++itr) {
                if (!Objects.equals(this.heightmaps[itr], other.heightmaps[itr])) {
                    return false;
                }
            }
            return true;
        }
        else {
            if (!(obj instanceof Map)) {
                return false;
            }
            final Map<?, ?> map = (Map<?, ?>)obj;
            if (this.size != map.size()) {
                return false;
            }
            for (int itr2 = 0; itr2 < HeightmapEnum.KEY_UNIVERSE_LENGTH; ++itr2) {
                if (this.heightmaps[itr2] == null) {
                    if (map.get(HeightmapEnum.KEY_UNIVERSE[itr2]) != null || !map.containsKey(HeightmapEnum.KEY_UNIVERSE[itr2])) {
                        return false;
                    }
                }
                else if (!this.heightmaps[itr2].equals(map.get(HeightmapEnum.KEY_UNIVERSE[itr2]))) {
                    return false;
                }
            }
            return true;
        }
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        for (int itr = 0; itr < HeightmapEnum.KEY_UNIVERSE_LENGTH; ++itr) {
            if (this.heightmaps[itr] != null) {
                hash += this.entryHashCode(itr);
            }
        }
        return hash;
    }
    
    private int entryHashCode(final int index) {
        return HeightmapEnum.KEY_UNIVERSE[index].hashCode() ^ this.heightmaps[index].hashCode();
    }
    
    static {
        KEY_UNIVERSE = Heightmap.Types.values();
        KEY_UNIVERSE_LENGTH = HeightmapEnum.KEY_UNIVERSE.length;
    }
    
    private class KeySet extends AbstractSet<Heightmap.Types>
    {
        @NotNull
        @Override
        public Iterator<Heightmap.Types> iterator() {
            return new KeyIterator();
        }
        
        @Override
        public int size() {
            return HeightmapEnum.this.size;
        }
        
        @Override
        public boolean contains(final Object key) {
            return HeightmapEnum.this.containsKey(key);
        }
        
        @Override
        public boolean remove(final Object key) {
            final int previousSize = HeightmapEnum.this.size;
            HeightmapEnum.this.remove(key);
            return HeightmapEnum.this.size != previousSize;
        }
        
        @Override
        public void clear() {
            HeightmapEnum.this.clear();
        }
    }
    
    private class EntrySet extends AbstractSet<Map.Entry<Heightmap.Types, Heightmap>>
    {
        @NotNull
        @Override
        public Iterator<Map.Entry<Heightmap.Types, Heightmap>> iterator() {
            return new EntryIterator();
        }
        
        @Override
        public boolean contains(final Object o) {
            if (o instanceof Map.Entry) {
                final Map.Entry<?, ?> entry = (Map.Entry<?, ?>)o;
                return HeightmapEnum.this.containsMapping(entry.getKey(), entry.getValue());
            }
            return false;
        }
        
        @Override
        public boolean remove(final Object o) {
            if (o instanceof Map.Entry) {
                final Map.Entry<?, ?> entry = (Map.Entry<?, ?>)o;
                return HeightmapEnum.this.removeMapping(entry.getKey(), entry.getValue());
            }
            return false;
        }
        
        @Override
        public int size() {
            return HeightmapEnum.this.size;
        }
        
        @Override
        public void clear() {
            HeightmapEnum.this.clear();
        }
        
        @Override
        public Object[] toArray() {
            return this.fillEntryArray(new Object[HeightmapEnum.this.size]);
        }
        
        @Override
        public <T> T[] toArray(T[] elements) {
            final int size = this.size();
            if (elements.length < size) {
                elements = Arrays.copyOf(elements, size);
            }
            else if (elements.length > size) {
                elements[size] = null;
            }
            return (T[])this.fillEntryArray((Object[])elements);
        }
        
        private <T> T[] fillEntryArray(final T[] elements) {
            int index = 0;
            for (int itr = 0, len = HeightmapEnum.this.heightmaps.length; itr < len; ++itr) {
                if (HeightmapEnum.this.heightmaps[itr] != null) {
                    elements[index++] = (T)new SimpleEntry((K)HeightmapEnum.KEY_UNIVERSE[itr], (V)HeightmapEnum.this.heightmaps[itr]);
                }
            }
            return elements;
        }
    }
    
    private class Values extends AbstractCollection<Heightmap>
    {
        @NotNull
        @Override
        public Iterator<Heightmap> iterator() {
            return new ValueIterator();
        }
        
        @Override
        public int size() {
            return HeightmapEnum.this.size;
        }
        
        @Override
        public boolean contains(final Object value) {
            return HeightmapEnum.this.containsValue(value);
        }
        
        @Override
        public boolean remove(final Object value) {
            for (int itr = 0, len = HeightmapEnum.this.heightmaps.length; itr < len; ++itr) {
                if (value.equals(HeightmapEnum.this.heightmaps[itr])) {
                    HeightmapEnum.this.heightmaps[itr] = null;
                    final HeightmapEnum this$0 = HeightmapEnum.this;
                    --this$0.size;
                    return true;
                }
            }
            return false;
        }
        
        @Override
        public void clear() {
            HeightmapEnum.this.clear();
        }
    }
    
    private class EntryIterator extends EnumMapIterator<Map.Entry<Heightmap.Types, Heightmap>>
    {
        private Entry lastReturnedEntry;
        
        @Override
        public Map.Entry<Heightmap.Types, Heightmap> next() {
            if (!this.hasNext()) {
                throw new NoSuchElementException();
            }
            final int currentIndex = this.index;
            ++this.index;
            return this.lastReturnedEntry = new Entry(currentIndex);
        }
        
        @Override
        public void remove() {
            if (this.lastReturnedEntry == null) {
                throw new IllegalStateException();
            }
            final int lastIndex = this.lastReturnedEntry.index;
            super.remove();
            HeightmapEnum.this.heightmaps[lastIndex] = null;
            this.lastReturnedEntry.index = -1;
            this.lastReturnedEntry = null;
        }
        
        private class Entry implements Map.Entry<Heightmap.Types, Heightmap>
        {
            private int index;
            
            private Entry(final int index) {
                this.index = index;
            }
            
            @Override
            public Heightmap.Types getKey() {
                return HeightmapEnum.KEY_UNIVERSE[this.index];
            }
            
            @Override
            public Heightmap getValue() {
                return HeightmapEnum.this.heightmaps[this.index];
            }
            
            @Override
            public Heightmap setValue(final Heightmap value) {
                return HeightmapEnum.this.heightmaps[this.index] = value;
            }
            
            @Override
            public boolean equals(final Object o) {
                if (this.index < 0) {
                    return o == this;
                }
                if (o instanceof Map.Entry) {
                    final Map.Entry<?, ?> e = (Map.Entry<?, ?>)o;
                    return e.getKey() == HeightmapEnum.KEY_UNIVERSE[this.index] && Objects.equals(e.getValue(), HeightmapEnum.this.heightmaps[this.index]);
                }
                return false;
            }
            
            @Override
            public int hashCode() {
                return (this.index < 0) ? super.hashCode() : HeightmapEnum.this.entryHashCode(this.index);
            }
            
            @Override
            public String toString() {
                return (this.index < 0) ? super.toString() : (String.valueOf(HeightmapEnum.KEY_UNIVERSE[this.index]) + "=" + String.valueOf(HeightmapEnum.this.heightmaps[this.index]));
            }
        }
    }
    
    private class KeyIterator extends EnumMapIterator<Heightmap.Types>
    {
        private KeyIterator(final HeightmapEnum heightmapEnum) {
            heightmapEnum.super();
        }
        
        @Override
        public Heightmap.Types next() {
            if (!this.hasNext()) {
                throw new NoSuchElementException();
            }
            final int currentIndex = this.index;
            ++this.index;
            this.lastReturnedIndex = currentIndex;
            return HeightmapEnum.KEY_UNIVERSE[this.lastReturnedIndex];
        }
    }
    
    private class ValueIterator extends EnumMapIterator<Heightmap>
    {
        @Override
        public Heightmap next() {
            if (!this.hasNext()) {
                throw new NoSuchElementException();
            }
            final int currentIndex = this.index;
            ++this.index;
            this.lastReturnedIndex = currentIndex;
            return HeightmapEnum.this.heightmaps[this.lastReturnedIndex];
        }
    }
    
    private abstract class EnumMapIterator<T> implements Iterator<T>
    {
        int index;
        int lastReturnedIndex;
        
        protected EnumMapIterator() {
            this.index = 0;
            this.lastReturnedIndex = -1;
        }
        
        @Override
        public boolean hasNext() {
            while (this.index < HeightmapEnum.this.heightmaps.length && HeightmapEnum.this.heightmaps[this.index] == null) {
                ++this.index;
            }
            return this.index != HeightmapEnum.this.heightmaps.length;
        }
        
        @Override
        public void remove() {
            if (HeightmapEnum.this.heightmaps[this.lastReturnedIndex] != null) {
                HeightmapEnum.this.heightmaps[this.lastReturnedIndex] = null;
                final HeightmapEnum this$0 = HeightmapEnum.this;
                --this$0.size;
            }
            this.lastReturnedIndex = -1;
        }
    }
}
