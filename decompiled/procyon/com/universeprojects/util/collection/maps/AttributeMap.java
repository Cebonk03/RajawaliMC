// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.maps;

import java.util.AbstractCollection;
import com.universeprojects.registry.modifiers.stable.impl.AttributeModifier;
import java.util.AbstractSet;
import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import java.util.Objects;
import org.jetbrains.annotations.Nullable;
import java.util.Iterator;
import org.jetbrains.annotations.NotNull;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.IdMap;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.core.Holder;
import java.util.Map;

public class AttributeMap implements Map<Holder<Attribute>, AttributeInstance>, Cloneable
{
    private static final IdMap<Holder<Attribute>> ATTRIBUTE_HOLDER_MAP;
    private int size;
    public transient AttributeInstance[] elements;
    private transient KeySet keys;
    private transient Values values;
    private transient EntrySet entries;
    
    public AttributeMap() {
        this.size = 0;
        this.elements = new AttributeInstance[BuiltInRegistries.ATTRIBUTE.size()];
    }
    
    public AttributeMap(@NotNull final Map<Holder<Attribute>, AttributeInstance> attributes) {
        this.size = 0;
        this.elements = new AttributeInstance[BuiltInRegistries.ATTRIBUTE.size()];
        for (final AttributeInstance instance : attributes.values()) {
            this.elements[instance.getAttribute().attributeIndex()] = instance;
            ++this.size;
        }
    }
    
    private void set(final int index, @Nullable final AttributeInstance instance) {
        final boolean empty = this.elements[index] == null;
        if (instance == null) {
            if (!empty) {
                --this.size;
                this.elements[index] = null;
            }
        }
        else {
            if (empty) {
                ++this.size;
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
    public final boolean containsKey(final Object key) {
        return this.elements[((Holder)key).attributeIndex()] != null;
    }
    
    @Override
    public final boolean containsValue(final Object value) {
        if (value instanceof final AttributeInstance val) {
            if (Objects.equals(this.elements[val.getAttribute().attributeIndex()], val)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public final AttributeInstance get(final Object key) {
        return this.elements[((Holder)key).attributeIndex()];
    }
    
    @Override
    public final AttributeInstance put(@NotNull final Holder<Attribute> key, final AttributeInstance value) {
        final int attributeIndex = key.attributeIndex();
        final AttributeInstance prev = this.elements[attributeIndex];
        this.set(attributeIndex, value);
        return prev;
    }
    
    @Override
    public final AttributeInstance remove(final Object key) {
        final int attributeIndex = ((Holder)key).attributeIndex();
        final AttributeInstance prev = this.elements[attributeIndex];
        this.set(attributeIndex, null);
        return prev;
    }
    
    @Override
    public final void putAll(@NotNull final Map<? extends Holder<Attribute>, ? extends AttributeInstance> attributes) {
        for (final AttributeInstance instance : attributes.values()) {
            if (instance != null) {
                this.set(instance.getAttribute().attributeIndex(), instance);
            }
        }
    }
    
    @Override
    public final void clear() {
        for (int itr = 0, len = this.elements.length; itr < len; ++itr) {
            this.elements[itr] = null;
        }
        this.size = 0;
    }
    
    @NotNull
    @Override
    public final Set<Holder<Attribute>> keySet() {
        if (this.keys == null) {
            this.keys = new KeySet();
        }
        return this.keys;
    }
    
    @NotNull
    @Override
    public final Collection<AttributeInstance> values() {
        if (this.values == null) {
            this.values = new Values();
        }
        return this.values;
    }
    
    @NotNull
    @Override
    public final Set<Entry<Holder<Attribute>, AttributeInstance>> entrySet() {
        if (this.entries == null) {
            this.entries = new EntrySet();
        }
        return this.entries;
    }
    
    @Override
    public final boolean equals(final Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof Map)) {
            return false;
        }
        final Map<?, ?> map = (Map<?, ?>)o;
        if (map.size() != this.size()) {
            return false;
        }
        if (o instanceof final AttributeMap that) {
            return Arrays.equals(this.elements, that.elements);
        }
        for (final Entry<?, ?> e : map.entrySet()) {
            final Object key = e.getKey();
            final Object value = e.getValue();
            if (!Objects.equals(this.get(key), value)) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public final int hashCode() {
        return Arrays.hashCode(this.elements);
    }
    
    public AttributeMap clone() {
        AttributeMap c;
        try {
            c = (AttributeMap)super.clone();
        }
        catch (final CloneNotSupportedException cantHappen) {
            throw new InternalError();
        }
        c.elements = this.elements.clone();
        c.entries = null;
        c.keys = null;
        c.values = null;
        return c;
    }
    
    private int findNextOccupied(final int start) {
        for (int itr = start, len = this.elements.length; itr < len; ++itr) {
            if (this.elements[itr] != null) {
                return itr;
            }
        }
        return -1;
    }
    
    public AttributeInstance[] elements() {
        return this.elements;
    }
    
    static {
        ATTRIBUTE_HOLDER_MAP = BuiltInRegistries.ATTRIBUTE.asHolderIdMap();
    }
    
    private final class KeySet extends AbstractSet<Holder<Attribute>>
    {
        @NotNull
        @Override
        public Iterator<Holder<Attribute>> iterator() {
            return new KeyIterator();
        }
        
        @Override
        public int size() {
            return AttributeMap.this.size;
        }
        
        @Override
        public boolean contains(final Object o) {
            return AttributeMap.this.containsKey(o);
        }
    }
    
    private final class KeyIterator implements Iterator<Holder<Attribute>>
    {
        private int currentIndex;
        private int nextIndex;
        
        private KeyIterator() {
            this.currentIndex = -1;
            this.nextIndex = AttributeMap.this.findNextOccupied(0);
        }
        
        @Override
        public boolean hasNext() {
            return this.nextIndex != -1;
        }
        
        @Override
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
    
    private final class Values extends AbstractCollection<AttributeInstance>
    {
        @NotNull
        @Override
        public Iterator<AttributeInstance> iterator() {
            return new ValueIterator();
        }
        
        @Override
        public int size() {
            return AttributeMap.this.size;
        }
        
        @Override
        public boolean contains(final Object o) {
            return AttributeMap.this.containsValue(o);
        }
    }
    
    private final class ValueIterator implements Iterator<AttributeInstance>
    {
        private int currentIndex;
        private int nextIndex;
        
        private ValueIterator() {
            this.currentIndex = -1;
            this.nextIndex = AttributeMap.this.findNextOccupied(0);
        }
        
        @Override
        public boolean hasNext() {
            return this.nextIndex != -1;
        }
        
        @Override
        public AttributeInstance next() {
            this.currentIndex = this.nextIndex;
            final AttributeInstance value = AttributeMap.this.elements[this.nextIndex];
            this.nextIndex = AttributeMap.this.findNextOccupied(this.nextIndex + 1);
            return value;
        }
        
        @Override
        public void remove() {
            AttributeMap.this.set(this.currentIndex, null);
            this.currentIndex = -1;
        }
    }
    
    private final class EntrySet extends AbstractSet<Entry<Holder<Attribute>, AttributeInstance>>
    {
        @NotNull
        @Override
        public Iterator<Entry<Holder<Attribute>, AttributeInstance>> iterator() {
            return new EntryIterator();
        }
        
        @Override
        public int size() {
            return AttributeMap.this.size;
        }
        
        @Override
        public boolean contains(final Object o) {
            if (o instanceof Entry) {
                final Entry<?, ?> e = (Entry<?, ?>)o;
                return Objects.equals(AttributeMap.this.get((Object)e.getKey()), e.getValue());
            }
            return false;
        }
    }
    
    private final class EntryIterator implements Iterator<Entry<Holder<Attribute>, AttributeInstance>>
    {
        private int currentIndex;
        private int nextIndex;
        
        private EntryIterator() {
            this.currentIndex = -1;
            this.nextIndex = AttributeMap.this.findNextOccupied(0);
        }
        
        @Override
        public boolean hasNext() {
            return this.nextIndex != -1;
        }
        
        @Override
        public Entry<Holder<Attribute>, AttributeInstance> next() {
            this.currentIndex = this.nextIndex;
            final AttributeInstance value = AttributeMap.this.elements[this.nextIndex];
            this.nextIndex = AttributeMap.this.findNextOccupied(this.nextIndex + 1);
            return new MapEntry(this.currentIndex, value);
        }
        
        @Override
        public void remove() {
            AttributeMap.this.set(this.currentIndex, null);
            this.currentIndex = -1;
        }
    }
    
    private final class MapEntry implements Entry<Holder<Attribute>, AttributeInstance>
    {
        private final int key;
        private AttributeInstance value;
        
        MapEntry(final int key, final AttributeInstance value) {
            this.key = key;
            this.value = value;
        }
        
        @Override
        public Holder<Attribute> getKey() {
            return AttributeModifier.ATTRIBUTE_HOLDER_ARRAY[this.key];
        }
        
        @Override
        public AttributeInstance getValue() {
            return this.value;
        }
        
        @Override
        public AttributeInstance setValue(final AttributeInstance newValue) {
            final AttributeInstance oldValue = this.value;
            this.value = newValue;
            AttributeMap.this.set(this.key, newValue);
            return oldValue;
        }
        
        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o instanceof Entry) {
                final Entry<?, ?> entry = (Entry<?, ?>)o;
                return Objects.equals(AttributeModifier.ATTRIBUTE_HOLDER_ARRAY[this.key], entry.getKey()) && Objects.equals(this.value, entry.getValue());
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            return Objects.hashCode(this.key) ^ Objects.hashCode(this.value);
        }
        
        @Override
        public String toString() {
            return this.key + "=" + String.valueOf(this.value);
        }
    }
}
