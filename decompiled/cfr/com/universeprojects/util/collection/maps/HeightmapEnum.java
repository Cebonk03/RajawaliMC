/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.collection.maps;

import java.util.AbstractCollection;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.NotNull;

public final class HeightmapEnum
extends AbstractMap<Heightmap.Types, Heightmap> {
    private static final Heightmap.Types[] KEY_UNIVERSE = Heightmap.Types.values();
    private static final int KEY_UNIVERSE_LENGTH = KEY_UNIVERSE.length;
    private final Heightmap[] heightmaps = new Heightmap[KEY_UNIVERSE_LENGTH];
    private int size;
    private Set<Heightmap.Types> keySet;
    private Set<Map.Entry<Heightmap.Types, Heightmap>> entrySet;
    private Collection<Heightmap> values;
    private static transient /* synthetic */ String sXrUOxrpRU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public int size() {
        return this.size;
    }

    @Override
    public boolean containsValue(Object value) {
        for (Heightmap heightmap : this.heightmaps) {
            if (!value.equals(heightmap)) continue;
            return true;
        }
        return false;
    }

    @Override
    public boolean containsKey(Object key) {
        return this.heightmaps[((Enum)key).ordinal()] != null;
    }

    private boolean containsMapping(Object key, Object value) {
        return value.equals(this.heightmaps[((Enum)key).ordinal()]);
    }

    @Override
    public Heightmap get(Object key) {
        return this.heightmaps[((Enum)key).ordinal()];
    }

    @Override
    public Heightmap put(Heightmap.Types key, Heightmap value) {
        int index = key.ordinal();
        Heightmap oldValue = this.heightmaps[index];
        this.heightmaps[index] = value;
        if (oldValue == null) {
            ++this.size;
        }
        return oldValue;
    }

    @Override
    public Heightmap remove(Object key) {
        int index = ((Enum)key).ordinal();
        Heightmap oldValue = this.heightmaps[index];
        this.heightmaps[index] = null;
        if (oldValue != null) {
            --this.size;
        }
        return oldValue;
    }

    private boolean removeMapping(Object key, Object value) {
        int index = ((Enum)key).ordinal();
        if (value.equals(this.heightmaps[index])) {
            this.heightmaps[index] = null;
            --this.size;
            return true;
        }
        return false;
    }

    @Override
    public void putAll(Map<? extends Heightmap.Types, ? extends Heightmap> map) {
        if (map instanceof HeightmapEnum) {
            HeightmapEnum other = (HeightmapEnum)map;
            for (int itr = 0; itr < KEY_UNIVERSE_LENGTH; ++itr) {
                Heightmap value = other.heightmaps[itr];
                if (value == null) continue;
                if (this.heightmaps[itr] == null) {
                    ++this.size;
                }
                this.heightmaps[itr] = value;
            }
        } else {
            super.putAll(map);
        }
    }

    @Override
    public void clear() {
        Arrays.fill(this.heightmaps, null);
        this.size = 0;
    }

    @Override
    @NotNull
    public Set<Heightmap.Types> keySet() {
        if (this.keySet == null) {
            this.keySet = new KeySet();
        }
        return this.keySet;
    }

    @Override
    @NotNull
    public Collection<Heightmap> values() {
        if (this.values == null) {
            this.values = new Values();
        }
        return this.values;
    }

    @Override
    @NotNull
    public Set<Map.Entry<Heightmap.Types, Heightmap>> entrySet() {
        if (this.entrySet == null) {
            this.entrySet = new EntrySet();
        }
        return this.entrySet;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof HeightmapEnum)) {
            if (!(obj instanceof Map)) {
                return false;
            }
            Map map = (Map)obj;
            if (this.size != map.size()) {
                return false;
            }
            for (int itr = 0; itr < KEY_UNIVERSE_LENGTH; ++itr) {
                if (!(this.heightmaps[itr] == null ? map.get(KEY_UNIVERSE[itr]) != null || !map.containsKey(KEY_UNIVERSE[itr]) : !this.heightmaps[itr].equals(map.get(KEY_UNIVERSE[itr])))) continue;
                return false;
            }
            return true;
        }
        HeightmapEnum other = (HeightmapEnum)obj;
        if (this.size != other.size) {
            return false;
        }
        for (int itr = 0; itr < KEY_UNIVERSE_LENGTH; ++itr) {
            if (Objects.equals(this.heightmaps[itr], other.heightmaps[itr])) continue;
            return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        for (int itr = 0; itr < KEY_UNIVERSE_LENGTH; ++itr) {
            if (this.heightmaps[itr] == null) continue;
            hash += this.entryHashCode(itr);
        }
        return hash;
    }

    private int entryHashCode(int index) {
        return KEY_UNIVERSE[index].hashCode() ^ this.heightmaps[index].hashCode();
    }

    private class KeySet
    extends AbstractSet<Heightmap.Types> {
        private static transient /* synthetic */ String wQjdRyxWwJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private KeySet() {
        }

        @Override
        @NotNull
        public Iterator<Heightmap.Types> iterator() {
            return new KeyIterator(HeightmapEnum.this);
        }

        @Override
        public int size() {
            return HeightmapEnum.this.size;
        }

        @Override
        public boolean contains(Object key) {
            return HeightmapEnum.this.containsKey(key);
        }

        @Override
        public boolean remove(Object key) {
            int previousSize = HeightmapEnum.this.size;
            HeightmapEnum.this.remove(key);
            return HeightmapEnum.this.size != previousSize;
        }

        @Override
        public void clear() {
            HeightmapEnum.this.clear();
        }
    }

    private class Values
    extends AbstractCollection<Heightmap> {
        private static transient /* synthetic */ String GuCSmNvdCr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private Values() {
        }

        @Override
        @NotNull
        public Iterator<Heightmap> iterator() {
            return new ValueIterator();
        }

        @Override
        public int size() {
            return HeightmapEnum.this.size;
        }

        @Override
        public boolean contains(Object value) {
            return HeightmapEnum.this.containsValue(value);
        }

        @Override
        public boolean remove(Object value) {
            int len = HeightmapEnum.this.heightmaps.length;
            for (int itr = 0; itr < len; ++itr) {
                if (!value.equals(HeightmapEnum.this.heightmaps[itr])) continue;
                HeightmapEnum.this.heightmaps[itr] = null;
                --HeightmapEnum.this.size;
                return true;
            }
            return false;
        }

        @Override
        public void clear() {
            HeightmapEnum.this.clear();
        }
    }

    private class EntrySet
    extends AbstractSet<Map.Entry<Heightmap.Types, Heightmap>> {
        private static transient /* synthetic */ String jOiZNMLAIS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private EntrySet() {
        }

        @Override
        @NotNull
        public Iterator<Map.Entry<Heightmap.Types, Heightmap>> iterator() {
            return new EntryIterator();
        }

        @Override
        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry)) {
                return false;
            }
            Map.Entry entry = (Map.Entry)o;
            return HeightmapEnum.this.containsMapping(entry.getKey(), entry.getValue());
        }

        @Override
        public boolean remove(Object o) {
            if (!(o instanceof Map.Entry)) {
                return false;
            }
            Map.Entry entry = (Map.Entry)o;
            return HeightmapEnum.this.removeMapping(entry.getKey(), entry.getValue());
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
        public Object @NotNull [] toArray() {
            return this.fillEntryArray(new Object[HeightmapEnum.this.size]);
        }

        @Override
        public <T> T @NotNull [] toArray(T[] elements) {
            int size = this.size();
            if (elements.length < size) {
                elements = Arrays.copyOf(elements, size);
            } else if (elements.length > size) {
                elements[size] = null;
            }
            return this.fillEntryArray(elements);
        }

        private <T> T[] fillEntryArray(T[] elements) {
            int index = 0;
            int len = HeightmapEnum.this.heightmaps.length;
            for (int itr = 0; itr < len; ++itr) {
                if (HeightmapEnum.this.heightmaps[itr] == null) continue;
                elements[index++] = new AbstractMap.SimpleEntry<Heightmap.Types, Heightmap>(KEY_UNIVERSE[itr], HeightmapEnum.this.heightmaps[itr]);
            }
            return elements;
        }
    }

    private abstract class EnumMapIterator<T>
    implements Iterator<T> {
        int index = 0;
        int lastReturnedIndex = -1;

        protected EnumMapIterator() {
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
                --HeightmapEnum.this.size;
            }
            this.lastReturnedIndex = -1;
        }
    }

    private class ValueIterator
    extends EnumMapIterator<Heightmap> {
        private static transient /* synthetic */ String HNuicdCPMC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private ValueIterator() {
        }

        @Override
        public Heightmap next() {
            int currentIndex;
            if (!this.hasNext()) {
                throw new NoSuchElementException();
            }
            this.lastReturnedIndex = currentIndex = this.index++;
            return HeightmapEnum.this.heightmaps[this.lastReturnedIndex];
        }
    }

    private class KeyIterator
    extends EnumMapIterator<Heightmap.Types> {
        private static transient /* synthetic */ String maiNiinpiw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private KeyIterator(HeightmapEnum heightmapEnum) {
        }

        @Override
        public Heightmap.Types next() {
            int currentIndex;
            if (!this.hasNext()) {
                throw new NoSuchElementException();
            }
            this.lastReturnedIndex = currentIndex = this.index++;
            return KEY_UNIVERSE[this.lastReturnedIndex];
        }
    }

    private class EntryIterator
    extends EnumMapIterator<Map.Entry<Heightmap.Types, Heightmap>> {
        private Entry lastReturnedEntry;
        private static transient /* synthetic */ String oVlTrHTRRE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private EntryIterator() {
        }

        @Override
        public Map.Entry<Heightmap.Types, Heightmap> next() {
            if (!this.hasNext()) {
                throw new NoSuchElementException();
            }
            int currentIndex = this.index++;
            this.lastReturnedEntry = new Entry(currentIndex);
            return this.lastReturnedEntry;
        }

        @Override
        public void remove() {
            if (this.lastReturnedEntry == null) {
                throw new IllegalStateException();
            }
            int lastIndex = this.lastReturnedEntry.index;
            super.remove();
            HeightmapEnum.this.heightmaps[lastIndex] = null;
            this.lastReturnedEntry.index = -1;
            this.lastReturnedEntry = null;
        }

        private class Entry
        implements Map.Entry<Heightmap.Types, Heightmap> {
            private int index;
            private static transient /* synthetic */ String lVpPktsFMd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            private Entry(int index) {
                this.index = index;
            }

            @Override
            public Heightmap.Types getKey() {
                return KEY_UNIVERSE[this.index];
            }

            @Override
            public Heightmap getValue() {
                return HeightmapEnum.this.heightmaps[this.index];
            }

            @Override
            public Heightmap setValue(Heightmap value) {
                HeightmapEnum.this.heightmaps[this.index] = value;
                return value;
            }

            @Override
            public boolean equals(Object o) {
                if (this.index < 0) {
                    return o == this;
                }
                if (!(o instanceof Map.Entry)) {
                    return false;
                }
                Map.Entry e = (Map.Entry)o;
                return e.getKey() == KEY_UNIVERSE[this.index] && Objects.equals(e.getValue(), HeightmapEnum.this.heightmaps[this.index]);
            }

            @Override
            public int hashCode() {
                return this.index < 0 ? super.hashCode() : HeightmapEnum.this.entryHashCode(this.index);
            }

            public String toString() {
                return this.index < 0 ? super.toString() : String.valueOf(KEY_UNIVERSE[this.index]) + "=" + String.valueOf(HeightmapEnum.this.heightmaps[this.index]);
            }
        }
    }
}

