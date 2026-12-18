package com.universeprojects.util.collection.maps;

import com.universeprojects.registry.modifiers.stable.impl.AttributeModifier;
import java.util.AbstractCollection;
import java.util.AbstractSet;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AttributeMap implements Map<Holder<Attribute>, AttributeInstance>, Cloneable {
   private static final IdMap<Holder<Attribute>> ATTRIBUTE_HOLDER_MAP = BuiltInRegistries.ATTRIBUTE.asHolderIdMap();
   private int size = 0;
   public transient AttributeInstance[] elements = new AttributeInstance[BuiltInRegistries.ATTRIBUTE.size()];
   private transient AttributeMap.KeySet keys;
   private transient AttributeMap.Values values;
   private transient AttributeMap.EntrySet entries;

   public AttributeMap() {
   }

   public AttributeMap(@NotNull Map<Holder<Attribute>, AttributeInstance> attributes) {
      for (AttributeInstance instance : attributes.values()) {
         this.elements[instance.getAttribute().attributeIndex()] = instance;
         this.size++;
      }
   }

   private void set(int index, @Nullable AttributeInstance instance) {
      boolean empty = this.elements[index] == null;
      if (instance == null) {
         if (!empty) {
            this.size--;
            this.elements[index] = null;
         }
      } else {
         if (empty) {
            this.size++;
         }

         this.elements[index] = instance;
      }
   }

   @Override
   public final int size() {
      return this.size;
   }

   @Override
   public final boolean isEmpty() {
      return this.size == 0;
   }

   @Override
   public final boolean containsKey(Object key) {
      return this.elements[((Holder)key).attributeIndex()] != null;
   }

   @Override
   public final boolean containsValue(Object value) {
      return value instanceof AttributeInstance val && Objects.equals(this.elements[val.getAttribute().attributeIndex()], val);
   }

   public final AttributeInstance get(Object key) {
      return this.elements[((Holder)key).attributeIndex()];
   }

   public final AttributeInstance put(@NotNull Holder<Attribute> key, AttributeInstance value) {
      int attributeIndex = key.attributeIndex();
      AttributeInstance prev = this.elements[attributeIndex];
      this.set(attributeIndex, value);
      return prev;
   }

   public final AttributeInstance remove(Object key) {
      int attributeIndex = ((Holder)key).attributeIndex();
      AttributeInstance prev = this.elements[attributeIndex];
      this.set(attributeIndex, null);
      return prev;
   }

   @Override
   public final void putAll(@NotNull Map<? extends Holder<Attribute>, ? extends AttributeInstance> attributes) {
      for (AttributeInstance instance : attributes.values()) {
         if (instance != null) {
            this.set(instance.getAttribute().attributeIndex(), instance);
         }
      }
   }

   @Override
   public final void clear() {
      int itr = 0;

      for (int len = this.elements.length; itr < len; itr++) {
         this.elements[itr] = null;
      }

      this.size = 0;
   }

   @NotNull
   @Override
   public final Set<Holder<Attribute>> keySet() {
      if (this.keys == null) {
         this.keys = new AttributeMap.KeySet();
      }

      return this.keys;
   }

   @NotNull
   @Override
   public final Collection<AttributeInstance> values() {
      if (this.values == null) {
         this.values = new AttributeMap.Values();
      }

      return this.values;
   }

   @NotNull
   @Override
   public final Set<Entry<Holder<Attribute>, AttributeInstance>> entrySet() {
      if (this.entries == null) {
         this.entries = new AttributeMap.EntrySet();
      }

      return this.entries;
   }

   @Override
   public final boolean equals(Object o) {
      if (o == this) {
         return true;
      }

      if (o instanceof Map<?, ?> map) {
         if (map.size() != this.size()) {
            return false;
         } else if (o instanceof AttributeMap that) {
            return Arrays.equals(this.elements, that.elements);
         } else {
            for (Entry<?, ?> e : map.entrySet()) {
               Object key = e.getKey();
               Object value = e.getValue();
               if (!Objects.equals(this.get(key), value)) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public final int hashCode() {
      return Arrays.hashCode(this.elements);
   }

   public AttributeMap clone() {
      AttributeMap c;
      try {
         c = (AttributeMap)super.clone();
      } catch (CloneNotSupportedException cantHappen) {
         throw new InternalError();
      }

      c.elements = (AttributeInstance[])this.elements.clone();
      c.entries = null;
      c.keys = null;
      c.values = null;
      return c;
   }

   private int findNextOccupied(int start) {
      int itr = start;

      for (int len = this.elements.length; itr < len; itr++) {
         if (this.elements[itr] != null) {
            return itr;
         }
      }

      return -1;
   }

   public AttributeInstance[] elements() {
      return this.elements;
   }

   private final class EntryIterator implements Iterator<Entry<Holder<Attribute>, AttributeInstance>> {
      private int currentIndex = -1;
      private int nextIndex = AttributeMap.this.findNextOccupied(0);

      @Override
      public boolean hasNext() {
         return this.nextIndex != -1;
      }

      public Entry<Holder<Attribute>, AttributeInstance> next() {
         this.currentIndex = this.nextIndex;
         AttributeInstance value = AttributeMap.this.elements[this.nextIndex];
         this.nextIndex = AttributeMap.this.findNextOccupied(this.nextIndex + 1);
         return AttributeMap.this.new MapEntry(this.currentIndex, value);
      }

      @Override
      public void remove() {
         AttributeMap.this.set(this.currentIndex, null);
         this.currentIndex = -1;
      }
   }

   private final class EntrySet extends AbstractSet<Entry<Holder<Attribute>, AttributeInstance>> {
      @NotNull
      @Override
      public Iterator<Entry<Holder<Attribute>, AttributeInstance>> iterator() {
         return AttributeMap.this.new EntryIterator();
      }

      @Override
      public int size() {
         return AttributeMap.this.size;
      }

      @Override
      public boolean contains(Object o) {
         return o instanceof Entry<?, ?> e ? Objects.equals(AttributeMap.this.get(e.getKey()), e.getValue()) : false;
      }
   }

   private final class KeyIterator implements Iterator<Holder<Attribute>> {
      private int currentIndex = -1;
      private int nextIndex = AttributeMap.this.findNextOccupied(0);

      @Override
      public boolean hasNext() {
         return this.nextIndex != -1;
      }

      public Holder<Attribute> next() {
         this.currentIndex = this.nextIndex;
         this.nextIndex = AttributeMap.this.findNextOccupied(this.nextIndex + 1);
         return AttributeModifier.ATTRIBUTE_HOLDER_ARRAY[this.currentIndex];
      }

      @Override
      public void remove() {
         AttributeMap.this.set(this.currentIndex, null);
         this.currentIndex = -1;
      }
   }

   private final class KeySet extends AbstractSet<Holder<Attribute>> {
      @NotNull
      @Override
      public Iterator<Holder<Attribute>> iterator() {
         return AttributeMap.this.new KeyIterator();
      }

      @Override
      public int size() {
         return AttributeMap.this.size;
      }

      @Override
      public boolean contains(Object o) {
         return AttributeMap.this.containsKey(o);
      }
   }

   private final class MapEntry implements Entry<Holder<Attribute>, AttributeInstance> {
      private final int key;
      private AttributeInstance value;

      MapEntry(int key, AttributeInstance value) {
         this.key = key;
         this.value = value;
      }

      public Holder<Attribute> getKey() {
         return AttributeModifier.ATTRIBUTE_HOLDER_ARRAY[this.key];
      }

      public AttributeInstance getValue() {
         return this.value;
      }

      public AttributeInstance setValue(AttributeInstance newValue) {
         AttributeInstance oldValue = this.value;
         this.value = newValue;
         AttributeMap.this.set(this.key, newValue);
         return oldValue;
      }

      @Override
      public boolean equals(Object o) {
         if (this == o) {
            return true;
         } else {
            return !(o instanceof Entry<?, ?> entry)
               ? false
               : Objects.equals(AttributeModifier.ATTRIBUTE_HOLDER_ARRAY[this.key], entry.getKey()) && Objects.equals(this.value, entry.getValue());
         }
      }

      @Override
      public int hashCode() {
         return Objects.hashCode(this.key) ^ Objects.hashCode(this.value);
      }

      @Override
      public String toString() {
         return this.key + "=" + this.value;
      }
   }

   private final class ValueIterator implements Iterator<AttributeInstance> {
      private int currentIndex = -1;
      private int nextIndex = AttributeMap.this.findNextOccupied(0);

      @Override
      public boolean hasNext() {
         return this.nextIndex != -1;
      }

      public AttributeInstance next() {
         this.currentIndex = this.nextIndex;
         AttributeInstance value = AttributeMap.this.elements[this.nextIndex];
         this.nextIndex = AttributeMap.this.findNextOccupied(this.nextIndex + 1);
         return value;
      }

      @Override
      public void remove() {
         AttributeMap.this.set(this.currentIndex, null);
         this.currentIndex = -1;
      }
   }

   private final class Values extends AbstractCollection<AttributeInstance> {
      @NotNull
      @Override
      public Iterator<AttributeInstance> iterator() {
         return AttributeMap.this.new ValueIterator();
      }

      @Override
      public int size() {
         return AttributeMap.this.size;
      }

      @Override
      public boolean contains(Object o) {
         return AttributeMap.this.containsValue(o);
      }
   }
}
