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
import java.util.AbstractMap.SimpleEntry;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.NotNull;

public final class HeightmapEnum extends AbstractMap<Heightmap.Types, Heightmap> {
   private static final Heightmap.Types[] KEY_UNIVERSE = Heightmap.Types.values();
   private static final int KEY_UNIVERSE_LENGTH = KEY_UNIVERSE.length;
   private final Heightmap[] heightmaps = new Heightmap[KEY_UNIVERSE_LENGTH];
   private int size;
   private Set<Heightmap.Types> keySet;
   private Set<java.util.Map.Entry<Heightmap.Types, Heightmap>> entrySet;
   private Collection<Heightmap> values;

   @Override
   public int size() {
      return this.size;
   }

   @Override
   public boolean containsValue(Object value) {
      for (Heightmap heightmap : this.heightmaps) {
         if (value.equals(heightmap)) {
            return true;
         }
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

   public Heightmap get(Object key) {
      return this.heightmaps[((Enum)key).ordinal()];
   }

   public Heightmap put(Heightmap.Types key, Heightmap value) {
      int index = key.ordinal();
      Heightmap oldValue = this.heightmaps[index];
      this.heightmaps[index] = value;
      if (oldValue == null) {
         this.size++;
      }

      return oldValue;
   }

   public Heightmap remove(Object key) {
      int index = ((Enum)key).ordinal();
      Heightmap oldValue = this.heightmaps[index];
      this.heightmaps[index] = null;
      if (oldValue != null) {
         this.size--;
      }

      return oldValue;
   }

   private boolean removeMapping(Object key, Object value) {
      int index = ((Enum)key).ordinal();
      if (value.equals(this.heightmaps[index])) {
         this.heightmaps[index] = null;
         this.size--;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void putAll(Map<? extends Heightmap.Types, ? extends Heightmap> map) {
      if (map instanceof HeightmapEnum other) {
         for (int itr = 0; itr < KEY_UNIVERSE_LENGTH; itr++) {
            Heightmap value = other.heightmaps[itr];
            if (value != null) {
               if (this.heightmaps[itr] == null) {
                  this.size++;
               }

               this.heightmaps[itr] = value;
            }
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

   @NotNull
   @Override
   public Set<Heightmap.Types> keySet() {
      if (this.keySet == null) {
         this.keySet = new HeightmapEnum.KeySet();
      }

      return this.keySet;
   }

   @NotNull
   @Override
   public Collection<Heightmap> values() {
      if (this.values == null) {
         this.values = new HeightmapEnum.Values();
      }

      return this.values;
   }

   @NotNull
   @Override
   public Set<Entry<Heightmap.Types, Heightmap>> entrySet() {
      if (this.entrySet == null) {
         this.entrySet = new HeightmapEnum.EntrySet();
      }

      return this.entrySet;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      }

      if (obj instanceof HeightmapEnum other) {
         if (this.size != other.size) {
            return false;
         }

         for (int itr = 0; itr < KEY_UNIVERSE_LENGTH; itr++) {
            if (!Objects.equals(this.heightmaps[itr], other.heightmaps[itr])) {
               return false;
            }
         }

         return true;
      } else if (!(obj instanceof Map<?, ?> map)) {
         return false;
      } else {
         if (this.size != map.size()) {
            return false;
         }

         for (int itr = 0; itr < KEY_UNIVERSE_LENGTH; itr++) {
            if (this.heightmaps[itr] == null) {
               if (map.get(KEY_UNIVERSE[itr]) != null || !map.containsKey(KEY_UNIVERSE[itr])) {
                  return false;
               }
            } else if (!this.heightmaps[itr].equals(map.get(KEY_UNIVERSE[itr]))) {
               return false;
            }
         }

         return true;
      }
   }

   @Override
   public int hashCode() {
      int hash = 0;

      for (int itr = 0; itr < KEY_UNIVERSE_LENGTH; itr++) {
         if (this.heightmaps[itr] != null) {
            hash += this.entryHashCode(itr);
         }
      }

      return hash;
   }

   private int entryHashCode(int index) {
      return KEY_UNIVERSE[index].hashCode() ^ this.heightmaps[index].hashCode();
   }

   private class EntryIterator extends HeightmapEnum.EnumMapIterator<Map.Entry<Heightmap.Types, Heightmap>> {
      private HeightmapEnum.EntryIterator.Entry lastReturnedEntry;

      public Map.Entry<Heightmap.Types, Heightmap> next() {
         if (!this.hasNext()) {
            throw new NoSuchElementException();
         }

         int currentIndex = this.index++;
         this.lastReturnedEntry = new HeightmapEnum.EntryIterator.Entry(currentIndex);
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

      private class Entry implements Map.Entry<Heightmap.Types, Heightmap> {
         private int index;

         private Entry(int index) {
            this.index = index;
         }

         public Heightmap.Types getKey() {
            return HeightmapEnum.KEY_UNIVERSE[this.index];
         }

         public Heightmap getValue() {
            return HeightmapEnum.this.heightmaps[this.index];
         }

         public Heightmap setValue(Heightmap value) {
            HeightmapEnum.this.heightmaps[this.index] = value;
            return value;
         }

         @Override
         public boolean equals(Object o) {
            if (this.index < 0) {
               return o == this;
            } else {
               return !(o instanceof Map.Entry<?, ?> e)
                  ? false
                  : e.getKey() == HeightmapEnum.KEY_UNIVERSE[this.index] && Objects.equals(e.getValue(), HeightmapEnum.this.heightmaps[this.index]);
            }
         }

         @Override
         public int hashCode() {
            return this.index < 0 ? super.hashCode() : HeightmapEnum.this.entryHashCode(this.index);
         }

         @Override
         public String toString() {
            return this.index < 0 ? super.toString() : HeightmapEnum.KEY_UNIVERSE[this.index] + "=" + HeightmapEnum.this.heightmaps[this.index];
         }
      }
   }

   private class EntrySet extends AbstractSet<java.util.Map.Entry<Heightmap.Types, Heightmap>> {
      @NotNull
      @Override
      public Iterator<Entry<Heightmap.Types, Heightmap>> iterator() {
         return HeightmapEnum.this.new EntryIterator();
      }

      @Override
      public boolean contains(Object o) {
         return o instanceof java.util.Map.Entry<?, ?> entry ? HeightmapEnum.this.containsMapping(entry.getKey(), entry.getValue()) : false;
      }

      @Override
      public boolean remove(Object o) {
         return o instanceof java.util.Map.Entry<?, ?> entry ? HeightmapEnum.this.removeMapping(entry.getKey(), entry.getValue()) : false;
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
            elements = (T[])Arrays.copyOf(elements, size);
         } else if (elements.length > size) {
            elements[size] = null;
         }

         return (T[])this.fillEntryArray(elements);
      }

      private <T> T[] fillEntryArray(T[] elements) {
         int index = 0;
         int itr = 0;

         for (int len = HeightmapEnum.this.heightmaps.length; itr < len; itr++) {
            if (HeightmapEnum.this.heightmaps[itr] != null) {
               elements[index++] = (T)(new SimpleEntry<Heightmap.Types, Heightmap>(HeightmapEnum.KEY_UNIVERSE[itr], HeightmapEnum.this.heightmaps[itr]));
            }
         }

         return elements;
      }
   }

   private abstract class EnumMapIterator<T> implements Iterator<T> {
      int index = 0;
      int lastReturnedIndex = -1;

      protected EnumMapIterator() {
      }

      @Override
      public boolean hasNext() {
         while (this.index < HeightmapEnum.this.heightmaps.length && HeightmapEnum.this.heightmaps[this.index] == null) {
            this.index++;
         }

         return this.index != HeightmapEnum.this.heightmaps.length;
      }

      @Override
      public void remove() {
         if (HeightmapEnum.this.heightmaps[this.lastReturnedIndex] != null) {
            HeightmapEnum.this.heightmaps[this.lastReturnedIndex] = null;
            HeightmapEnum.this.size--;
         }

         this.lastReturnedIndex = -1;
      }
   }

   private class KeyIterator extends HeightmapEnum.EnumMapIterator<Heightmap.Types> {
      public Heightmap.Types next() {
         if (!this.hasNext()) {
            throw new NoSuchElementException();
         }

         int currentIndex = this.index++;
         this.lastReturnedIndex = currentIndex;
         return HeightmapEnum.KEY_UNIVERSE[this.lastReturnedIndex];
      }
   }

   private class KeySet extends AbstractSet<Heightmap.Types> {
      @NotNull
      @Override
      public Iterator<Heightmap.Types> iterator() {
         return HeightmapEnum.this.new KeyIterator();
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

   private class ValueIterator extends HeightmapEnum.EnumMapIterator<Heightmap> {
      public Heightmap next() {
         if (!this.hasNext()) {
            throw new NoSuchElementException();
         }

         int currentIndex = this.index++;
         this.lastReturnedIndex = currentIndex;
         return HeightmapEnum.this.heightmaps[this.lastReturnedIndex];
      }
   }

   private class Values extends AbstractCollection<Heightmap> {
      @NotNull
      @Override
      public Iterator<Heightmap> iterator() {
         return HeightmapEnum.this.new ValueIterator();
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
         int itr = 0;

         for (int len = HeightmapEnum.this.heightmaps.length; itr < len; itr++) {
            if (value.equals(HeightmapEnum.this.heightmaps[itr])) {
               HeightmapEnum.this.heightmaps[itr] = null;
               HeightmapEnum.this.size--;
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
}
