/*
 * Decompiled with CFR 0.152.
 */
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
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AttributeMap
implements Map<Holder<Attribute>, AttributeInstance>,
Cloneable {
    private static final IdMap<Holder<Attribute>> ATTRIBUTE_HOLDER_MAP = BuiltInRegistries.ATTRIBUTE.asHolderIdMap();
    private int size = 0;
    public transient AttributeInstance[] elements = new AttributeInstance[BuiltInRegistries.ATTRIBUTE.size()];
    private transient KeySet keys;
    private transient Values values;
    private transient EntrySet entries;
    private static transient /* synthetic */ String rljsxFhmcs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public AttributeMap() {
    }

    public AttributeMap(@NotNull Map<Holder<Attribute>, AttributeInstance> attributes) {
        Iterator<AttributeInstance> iterator = attributes.values().iterator();
        while (iterator.hasNext()) {
            AttributeInstance instance;
            this.elements[instance.getAttribute().attributeIndex()] = instance = iterator.next();
            ++this.size;
        }
    }

    private void set(int index, @Nullable AttributeInstance instance) {
        boolean empty;
        boolean bl = empty = this.elements[index] == null;
        if (instance == null) {
            if (!empty) {
                --this.size;
                this.elements[index] = null;
            }
        } else {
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
    public final boolean containsKey(Object key) {
        return this.elements[((Holder)key).attributeIndex()] != null;
    }

    @Override
    public final boolean containsValue(Object value) {
        AttributeInstance val;
        return value instanceof AttributeInstance && Objects.equals(this.elements[(val = (AttributeInstance)value).getAttribute().attributeIndex()], val);
    }

    @Override
    public final AttributeInstance get(Object key) {
        return this.elements[((Holder)key).attributeIndex()];
    }

    @Override
    public final AttributeInstance put(@NotNull Holder<Attribute> key, AttributeInstance value) {
        int attributeIndex = key.attributeIndex();
        AttributeInstance prev = this.elements[attributeIndex];
        this.set(attributeIndex, value);
        return prev;
    }

    @Override
    public final AttributeInstance remove(Object key) {
        int attributeIndex = ((Holder)key).attributeIndex();
        AttributeInstance prev = this.elements[attributeIndex];
        this.set(attributeIndex, null);
        return prev;
    }

    @Override
    public final void putAll(@NotNull Map<? extends Holder<Attribute>, ? extends AttributeInstance> attributes) {
        for (AttributeInstance attributeInstance : attributes.values()) {
            if (attributeInstance == null) continue;
            this.set(attributeInstance.getAttribute().attributeIndex(), attributeInstance);
        }
    }

    @Override
    public final void clear() {
        int len = this.elements.length;
        for (int itr = 0; itr < len; ++itr) {
            this.elements[itr] = null;
        }
        this.size = 0;
    }

    @Override
    @NotNull
    public final Set<Holder<Attribute>> keySet() {
        if (this.keys == null) {
            this.keys = new KeySet();
        }
        return this.keys;
    }

    @Override
    @NotNull
    public final Collection<AttributeInstance> values() {
        if (this.values == null) {
            this.values = new Values();
        }
        return this.values;
    }

    @Override
    @NotNull
    public final Set<Map.Entry<Holder<Attribute>, AttributeInstance>> entrySet() {
        if (this.entries == null) {
            this.entries = new EntrySet();
        }
        return this.entries;
    }

    @Override
    public final boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof Map)) {
            return false;
        }
        Map map = (Map)o;
        if (map.size() != this.size()) {
            return false;
        }
        if (o instanceof AttributeMap) {
            AttributeMap that = (AttributeMap)o;
            return Arrays.equals(this.elements, that.elements);
        }
        for (Map.Entry e : map.entrySet()) {
            Object key = e.getKey();
            Object value = e.getValue();
            if (Objects.equals(this.get(key), value)) continue;
            return false;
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
        catch (CloneNotSupportedException cantHappen) {
            throw new InternalError();
        }
        c.elements = (AttributeInstance[])this.elements.clone();
        c.entries = null;
        c.keys = null;
        c.values = null;
        return c;
    }

    private int findNextOccupied(int start) {
        int len = this.elements.length;
        for (int itr = start; itr < len; ++itr) {
            if (this.elements[itr] == null) continue;
            return itr;
        }
        return -1;
    }

    public AttributeInstance[] elements() {
        return this.elements;
    }

    private final class KeySet
    extends AbstractSet<Holder<Attribute>> {
        private static transient /* synthetic */ String UQKSPRZwkU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private KeySet() {
        }

        @Override
        @NotNull
        public Iterator<Holder<Attribute>> iterator() {
            return new KeyIterator();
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

    private final class Values
    extends AbstractCollection<AttributeInstance> {
        private static transient /* synthetic */ String hfvYFsVkNT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private Values() {
        }

        @Override
        @NotNull
        public Iterator<AttributeInstance> iterator() {
            return new ValueIterator();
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

    private final class EntrySet
    extends AbstractSet<Map.Entry<Holder<Attribute>, AttributeInstance>> {
        private static transient /* synthetic */ String VUhTVxJjgx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private EntrySet() {
        }

        @Override
        @NotNull
        public Iterator<Map.Entry<Holder<Attribute>, AttributeInstance>> iterator() {
            return new EntryIterator();
        }

        @Override
        public int size() {
            return AttributeMap.this.size;
        }

        @Override
        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry)) {
                return false;
            }
            Map.Entry e = (Map.Entry)o;
            return Objects.equals(AttributeMap.this.get(e.getKey()), e.getValue());
        }
    }

    private final class MapEntry
    implements Map.Entry<Holder<Attribute>, AttributeInstance> {
        private final int key;
        private AttributeInstance value;
        private static transient /* synthetic */ String iXNOdwiNZS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        MapEntry(int key, AttributeInstance value) {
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
            }
            if (!(o instanceof Map.Entry)) {
                return false;
            }
            Map.Entry entry = (Map.Entry)o;
            return Objects.equals(AttributeModifier.ATTRIBUTE_HOLDER_ARRAY[this.key], entry.getKey()) && Objects.equals(this.value, entry.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(this.key) ^ Objects.hashCode(this.value);
        }

        public String toString() {
            return this.key + "=" + String.valueOf(this.value);
        }
    }

    private final class EntryIterator
    implements Iterator<Map.Entry<Holder<Attribute>, AttributeInstance>> {
        private int currentIndex = -1;
        private int nextIndex = AttributeMap.this.findNextOccupied(0);
        private static transient /* synthetic */ String QwzoAVGoxP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private EntryIterator() {
        }

        @Override
        public boolean hasNext() {
            return this.nextIndex != -1;
        }

        @Override
        public Map.Entry<Holder<Attribute>, AttributeInstance> next() {
            this.currentIndex = this.nextIndex;
            AttributeInstance value = AttributeMap.this.elements[this.nextIndex];
            this.nextIndex = AttributeMap.this.findNextOccupied(this.nextIndex + 1);
            return new MapEntry(this.currentIndex, value);
        }

        @Override
        public void remove() {
            AttributeMap.this.set(this.currentIndex, null);
            this.currentIndex = -1;
        }
    }

    private final class ValueIterator
    implements Iterator<AttributeInstance> {
        private int currentIndex = -1;
        private int nextIndex = AttributeMap.this.findNextOccupied(0);
        private static transient /* synthetic */ String mGPnCkHiVi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private ValueIterator() {
        }

        @Override
        public boolean hasNext() {
            return this.nextIndex != -1;
        }

        @Override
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

    private final class KeyIterator
    implements Iterator<Holder<Attribute>> {
        private int currentIndex = -1;
        private int nextIndex = AttributeMap.this.findNextOccupied(0);
        private static transient /* synthetic */ String fUhYMGoxoi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private KeyIterator() {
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
}

